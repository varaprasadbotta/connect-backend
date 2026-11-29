import { Bookmark, Hash, TrendingUp } from "lucide-react"
import { Link, useParams, useSearchParams } from "react-router-dom"
import { routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { EmptyState, PageHeading, PagedPanel } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { FeedView } from "@/features/feed/FeedView"
import { TrendingList } from "@/features/layout/LayoutView"
import { SearchBox } from "@/features/layout/SearchBox"
import { PostList } from "@/features/posts/PostList"
import { useExploreFeed, useHomeFeed } from "@/hooks/useDiscovery"
import { useHashtagPosts, useTrendingHashtags } from "@/hooks/useEnhancements"
import { useBookmarks } from "@/hooks/useInteractions"
import { usePage } from "@/hooks/usePage"
import { usePosts } from "@/hooks/usePosts"

export function HomeContainer() {
  const { session } = useSession()
  const [params] = useSearchParams()
  const following = params.get("view") === "following"
  const { page, size, setPage } = usePage(following ? "following" : "home")
  const home = useHomeFeed(following ? session?.user.id : undefined, page, size)
  const explore = useExploreFeed(page, size, !following)
  return <FeedView user={session?.user} following={following} query={following ? home : explore} onPage={setPage} />
}

export function ExploreContainer() {
  const { page, size, setPage } = usePage("explore")
  const query = useExploreFeed(page, size)
  return (
    <>
      <PageHeading title="Explore" description="Discover recent posts from the Connect community." />
      <div className="mb-4 xl:hidden"><SearchBox /></div>
      <div className="mb-4 flex flex-wrap gap-2">
        <Button asChild variant="outline" size="sm"><Link to={routes.trending}><TrendingUp /> Trending hashtags</Link></Button>
        <Button asChild variant="ghost" size="sm"><Link to={routes.allPosts}>All posts</Link></Button>
      </div>
      <PostList query={query} onPage={setPage} empty={<EmptyState title="No posts to explore yet" />} />
    </>
  )
}

export function AllPostsContainer() {
  const { page, size, setPage } = usePage("all-posts")
  const query = usePosts(page, size)
  return <>
    <PageHeading title="All posts" />
    <PostList query={query} onPage={setPage} empty={<EmptyState title="No posts yet" />} />
  </>
}

export function BookmarksContainer() {
  const { session } = useSession()
  const { page, size, setPage } = usePage("bookmarks")
  const query = useBookmarks(session?.user.id, page, size)
  return <>
    <PageHeading title="Bookmarks" description="Posts you’ve saved for later." />
    <PostList query={query} onPage={setPage} bookmarked
      empty={<EmptyState icon={Bookmark} title="No bookmarks yet" description="Save a post to find it here later." />} />
  </>
}

export function HashtagContainer() {
  const { tag: parameter = "" } = useParams()
  const tag = /^[\p{L}\p{N}_][\p{L}\p{M}\p{N}_]*$/u.test(parameter) ? parameter.toLowerCase() : ""
  const { page, size, setPage } = usePage("tag:" + tag)
  const query = useHashtagPosts(tag, page, size)
  if (!tag) return <EmptyState icon={Hash} title="Invalid hashtag" />
  return <>
    <PageHeading title={"#" + tag} />
    <PostList query={query} onPage={setPage} empty={<EmptyState icon={Hash} title="No posts use this hashtag yet" />} />
  </>
}

export function TrendingContainer() {
  const { page, size, setPage } = usePage("trending")
  const query = useTrendingHashtags(page, size)
  return <>
    <PageHeading title="Trending hashtags" description="The most-used hashtags in the last 24 hours." />
    <PagedPanel query={query} onPage={setPage} empty={<EmptyState icon={TrendingUp} title="No trending hashtags yet" />}>
      {(items) => <div className="rounded-2xl border bg-card p-4"><TrendingList tags={items} /></div>}
    </PagedPanel>
  </>
}
