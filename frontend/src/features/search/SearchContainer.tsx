import { Search } from "lucide-react"
import { useSearchParams } from "react-router-dom"
import { routes } from "@/app/paths"
import { EmptyState, PageHeading, PagedPanel } from "@/components/Feedback"
import { Identity } from "@/components/Identity"
import { SectionTabs } from "@/components/SectionTabs"
import { SearchBox } from "@/features/layout/SearchBox"
import { PostList } from "@/features/posts/PostList"
import { useSearchPosts, useSearchUsers } from "@/hooks/useDiscovery"
import { usePage } from "@/hooks/usePage"

export function SearchContainer() {
  const [params] = useSearchParams()
  const q = (params.get("q") || "").trim()
  const people = params.get("type") === "people"
  const term = q.length <= 100 ? q : ""
  const { page, size, setPage } = usePage(JSON.stringify([term, people]))
  const users = useSearchUsers(people ? term : "", page, size)
  const posts = useSearchPosts(!people ? term : "", page, size)
  const postsPath = routes.search + "?" + new URLSearchParams({ q }).toString()
  const peoplePath = routes.search + "?" + new URLSearchParams({ q, type: "people" }).toString()

  return (
    <>
      <PageHeading title="Search" />
      <div className="mb-4 xl:hidden"><SearchBox key={q} initialQuery={q} /></div>
      <SectionTabs label="Search results" tabs={[
        { label: "Posts", to: postsPath, selected: !people },
        { label: "People", to: peoplePath, selected: people },
      ]} />
      {!term ? <EmptyState icon={Search} title={q ? "Search is limited to 100 characters" : "Find people and posts"} description="Enter a name, username, or keyword." />
        : people
          ? <PagedPanel query={users} onPage={setPage} empty={<EmptyState icon={Search} title="No matching people" />}>
              {(items) => <div className="grid divide-y rounded-2xl border bg-card">
                {items.map((user) => <div key={user.id} className="p-4"><Identity user={user} /></div>)}
              </div>}
            </PagedPanel>
          : <PostList query={posts} onPage={setPage} empty={<EmptyState icon={Search} title="No matching posts" />} />}
    </>
  )
}
