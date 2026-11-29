import { ArrowUpRight, Compass, PenLine, UsersRound } from "lucide-react"
import { Link } from "react-router-dom"
import { routes } from "@/app/paths"
import { EmptyState, PageHeading } from "@/components/Feedback"
import { UserAvatar } from "@/components/Identity"
import { SectionTabs } from "@/components/SectionTabs"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { PostList } from "@/features/posts/PostList"
import type { Query } from "@/hooks/useApi"
import type { Page, Post, UserProfile } from "@/types/api"

export function FeedView({ user, following, query, onPage }: {
  user?: UserProfile
  following: boolean
  query: Query<Page<Post>>
  onPage: (page: number) => void
}) {
  return (
    <>
      <PageHeading title="Home" description="Catch up on posts from across Connect."
        action={<Button variant="outline" size="sm" asChild className="hidden bg-card sm:inline-flex"><Link to={routes.explore}><Compass /> Explore</Link></Button>} />
      <SectionTabs label="Home feed" tabs={[
        { label: "For you", to: routes.home, selected: !following },
        { label: "Following", to: routes.home + "?view=following", selected: following },
      ]} />
      <Card className="mb-4 flex flex-row items-center gap-3 rounded-[18px] border-border p-3.5 shadow-none sm:p-4">
        {user ? <UserAvatar user={user} /> : (
          <div className="grid size-11 shrink-0 place-items-center rounded-full bg-[#eee7fd] text-primary"><PenLine size={18} /></div>
        )}
        <Link to={routes.compose} className="min-w-0 flex-1 rounded-xl bg-muted px-3 py-2.5 text-sm text-muted-foreground hover:bg-[#f0eafa]">
          What’s on your mind?
        </Link>
        <Button asChild size="sm" className="rounded-lg"><Link to={routes.compose}>{user ? "New post" : "Sign in to post"}</Link></Button>
      </Card>
      {following && !user ? (
        <EmptyState title="See posts from people you follow" icon={UsersRound}
          action={<Button asChild><Link to={routes.signIn} state={{ from: routes.home + "?view=following" }}>Sign in <ArrowUpRight /></Link></Button>} />
      ) : (
        <PostList query={query} onPage={onPage} empty={following
          ? <EmptyState title="No posts from followed accounts" icon={UsersRound} description="Explore Connect to find people to follow."
              action={<Button variant="outline" asChild><Link to={routes.explore}>Explore <ArrowUpRight /></Link></Button>} />
          : <EmptyState title="No posts yet" description="Start the conversation with your first post." />} />
      )}
    </>
  )
}
