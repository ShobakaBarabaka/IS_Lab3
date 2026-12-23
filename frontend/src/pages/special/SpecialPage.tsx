import CacheStatsCard from './CacheStatsCard'
import CountCard from './CountCard'
import DestroyCard from './DestroyCard'
import GroupCard from './GroupCard'
import SearchCard from './SearchCard'
import SwapCard from './SwapCard'

export default function SpecialPage() {
    return (
        <section>
            <div className="ops">
                <GroupCard />
                <CountCard />
                <SearchCard />
                <SwapCard />
                <DestroyCard />
                <CacheStatsCard />
            </div>
        </section>
    )
}