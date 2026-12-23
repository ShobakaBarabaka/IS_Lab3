package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.*;
import com.shobakaBarabaka.infSys3.exception.ImportValidationException;
import com.shobakaBarabaka.infSys3.mapper.BookCreatureMapper;
import com.shobakaBarabaka.infSys3.mapper.MagicCityMapper;
import com.shobakaBarabaka.infSys3.mapper.RingMapper;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import com.shobakaBarabaka.infSys3.model.Ring;
import com.shobakaBarabaka.infSys3.repository.BookCreatureRepository;
import com.shobakaBarabaka.infSys3.repository.MagicCityRepository;
import com.shobakaBarabaka.infSys3.repository.RingRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.shobakaBarabaka.infSys3.exception.NotFoundException;
import com.shobakaBarabaka.infSys3.fault.FaultInjector;
import com.shobakaBarabaka.infSys3.fault.FaultPoint;
import com.shobakaBarabaka.infSys3.model.FileState;
import com.shobakaBarabaka.infSys3.model.ImportOperation;
import com.shobakaBarabaka.infSys3.model.ImportStatus;
import com.shobakaBarabaka.infSys3.repository.ImportOperationRepository;

import java.time.ZonedDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
public class ImportExecutor {

    private static final int MAX_RECORDS = 1000;
    private static final int MAX_ERRORS = 100;

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final BookCreatureRepository creatureRepository;
    private final RingRepository ringRepository;
    private final MagicCityRepository cityRepository;
    private final BookCreatureMapper creatureMapper;
    private final RingMapper ringMapper;
    private final MagicCityMapper cityMapper;
    private final ApplicationEventPublisher events;
    private final ImportOperationRepository operations;
    private final FaultInjector faults;


    @Transactional(isolation = Isolation.SERIALIZABLE)
    public int run(Long operationId, byte[] content) {
        List<ImportCreatureRecord> records = parse(content);
        validate(records);
        int created = create(records);
        markSuccess(operationId, created);
        faults.hit(FaultPoint.BEFORE_DB_COMMIT);
        return created;
    }

    private void markSuccess(Long operationId, int created) {
        ImportOperation op = operations.findById(operationId)
                .orElseThrow(() -> new NotFoundException("Операция импорта не найдена"));
        if (op.getStatus() != ImportStatus.IN_PROGRESS) {
            throw new IllegalStateException("Операция импорта #" + operationId + " уже завершена");
        }
        op.setStatus(ImportStatus.SUCCESS);
        op.setImportedCount(created);
        op.setErrorMessage(null);
        op.setFinishedAt(ZonedDateTime.now());
        op.setFileState(FileState.PENDING);
        events.publishEvent(new ChangeEvent("import", "UPDATED", operationId));
    }


    private List<ImportCreatureRecord> parse(byte[] content) {
        List<ImportCreatureRecord> records;
        try {
            records = objectMapper.readValue(content, new TypeReference<List<ImportCreatureRecord>>() {});
        } catch (JacksonException e) {
            throw ImportValidationException.file(
                    "Некорректный JSON (ожидается массив объектов): " + e.getOriginalMessage());
        }
        if (records == null || records.isEmpty()) {
            throw ImportValidationException.file("Файл не содержит ни одной записи");
        }
        if (records.size() > MAX_RECORDS) {
            throw ImportValidationException.file("В файле больше " + MAX_RECORDS + " записей");
        }
        return records;
    }



    private void validate(List<ImportCreatureRecord> records) {
        List<ImportError> errors = new ArrayList<>();
        Set<String> creatureNames = new HashSet<>();
        Map<String, MagicCityRequest> citiesInFile = new HashMap<>();
        Map<String, RingRequest> ringsInFile = new HashMap<>();

        for (int i = 0; i < records.size() && errors.size() < MAX_ERRORS; i++) {
            int row = i + 1;
            ImportCreatureRecord r = records.get(i);
            if (r == null) {
                errors.add(new ImportError(row, "record", "Запись пуста"));
                continue;
            }

            List<ConstraintViolation<ImportCreatureRecord>> violations =
                    new ArrayList<>(validator.validate(r));
            if (!violations.isEmpty()) {
                violations.sort(Comparator.comparing(v -> v.getPropertyPath().toString()));
                for (ConstraintViolation<ImportCreatureRecord> v : violations) {
                    errors.add(new ImportError(row, v.getPropertyPath().toString(), v.getMessage()));
                }
                continue;
            }

            checkCreatureName(row, r.name().strip(), creatureNames, errors);
            if (r.creatureLocation() != null) {
                checkCity(row, normalize(r.creatureLocation()), citiesInFile, errors);
            }
            if (r.ring() != null) {
                checkRing(row, normalize(r.ring()), ringsInFile, errors);
            }
        }

        if (!errors.isEmpty()) {
            if (errors.size() >= MAX_ERRORS) {
                errors.add(new ImportError(0, "file", "Показаны первые ошибки, остальное не проверялось"));
            }
            throw new ImportValidationException(errors);
        }
    }

    private void checkCreatureName(int row, String name, Set<String> seen, List<ImportError> errors) {
        if (!seen.add(name)) {
            errors.add(new ImportError(row, "name", "Имя «" + name + "» повторяется в файле"));
        } else if (creatureRepository.existsByName(name)) {
            errors.add(new ImportError(row, "name", "Существо с именем «" + name + "» уже существует"));
        }
    }

    private void checkCity(int row, MagicCityRequest city, Map<String, MagicCityRequest> inFile,
                           List<ImportError> errors) {
        MagicCityRequest previous = inFile.putIfAbsent(city.name(), city);
        if (previous != null) {
            if (!sameCity(previous, city)) {
                errors.add(new ImportError(row, "creatureLocation.name",
                        "Город «" + city.name() + "» описан в файле по-разному"));
            }
            return;
        }
        cityRepository.findFirstByName(city.name()).ifPresent(existing -> {
            if (!sameCity(existing, city)) {
                errors.add(new ImportError(row, "creatureLocation.name",
                        "Город «" + city.name() + "» уже существует с другими значениями полей"));
            }
        });
    }

    private void checkRing(int row, RingRequest ring, Map<String, RingRequest> inFile,
                           List<ImportError> errors) {
        RingRequest previous = inFile.putIfAbsent(ring.name(), ring);
        if (previous != null) {
            if (Double.compare(previous.weight(), ring.weight()) != 0) {
                errors.add(new ImportError(row, "ring.name",
                        "Кольцо «" + ring.name() + "» описано в файле по-разному"));
            }
            return;
        }
        ringRepository.findFirstByName(ring.name()).ifPresent(existing -> {
            if (Double.compare(existing.getWeight(), ring.weight()) != 0) {
                errors.add(new ImportError(row, "ring.name",
                        "Кольцо «" + ring.name() + "» уже существует с другим весом"));
            }
        });
    }


    private int create(List<ImportCreatureRecord> records) {
        Map<String, MagicCity> cities = new HashMap<>();
        Map<String, Ring> rings = new HashMap<>();
        int createdCreatures = 0;
        int createdCities = 0;
        int createdRings = 0;

        for (ImportCreatureRecord r : records) {
            MagicCity city = null;
            if (r.creatureLocation() != null) {
                MagicCityRequest c = normalize(r.creatureLocation());
                city = cities.get(c.name());
                if (city == null) {
                    city = cityRepository.findFirstByName(c.name()).orElse(null);
                    if (city == null) {
                        city = cityRepository.save(cityMapper.toEntity(c));
                        createdCities++;
                    }
                    cities.put(c.name(), city);
                }
            }

            Ring ring = null;
            if (r.ring() != null) {
                RingRequest rr = normalize(r.ring());
                ring = rings.get(rr.name());
                if (ring == null) {
                    ring = ringRepository.findFirstByName(rr.name()).orElse(null);
                    if (ring == null) {
                        ring = ringRepository.save(ringMapper.toEntity(rr));
                        createdRings++;
                    }
                    rings.put(rr.name(), ring);
                }
            }

            BookCreatureRequest req = new BookCreatureRequest(
                    r.name().strip(), r.coordinates(), r.age(), r.creatureType(),
                    null, r.attackLevel(), r.defenseLevel(), null, null);
            creatureRepository.save(creatureMapper.toEntity(req, city, ring));
            createdCreatures++;
        }

        events.publishEvent(new ChangeEvent("creature", "CREATED", null));
        if (createdCities > 0) events.publishEvent(new ChangeEvent("city", "CREATED", null));
        if (createdRings > 0) events.publishEvent(new ChangeEvent("ring", "CREATED", null));
        return createdCreatures;
    }


    private MagicCityRequest normalize(MagicCityRequest c) {
        return new MagicCityRequest(c.name().strip(), c.area(), c.population(),
                c.establishmentDate(), c.governor(), c.capital(), c.populationDensity(), null);
    }

    private RingRequest normalize(RingRequest r) {
        return new RingRequest(r.name().strip(), r.weight(), null);
    }

    private boolean sameCity(MagicCityRequest a, MagicCityRequest b) {
        return Objects.equals(a.area(), b.area())
                && Objects.equals(a.population(), b.population())
                && sameInstant(a.establishmentDate(), b.establishmentDate())
                && a.governor() == b.governor()
                && Objects.equals(a.capital(), b.capital())
                && Objects.equals(a.populationDensity(), b.populationDensity());
    }

    private boolean sameCity(MagicCity e, MagicCityRequest r) {
        return e.getArea() == r.area()
                && e.getPopulation() == r.population()
                && sameInstant(e.getEstablishmentDate(), r.establishmentDate())
                && e.getGovernor() == r.governor()
                && Objects.equals(e.getCapital(), r.capital())
                && Objects.equals(e.getPopulationDensity(), r.populationDensity());
    }

    private boolean sameInstant(ZonedDateTime a, ZonedDateTime b) {
        if (a == null || b == null) return a == b;
        return a.toInstant().equals(b.toInstant());
    }
}