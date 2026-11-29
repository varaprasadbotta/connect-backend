import type { ReactNode } from "react"
import { PagedPanel } from "@/components/Feedback"
import { PostCardContainer } from "@/features/posts/PostCardContainer"
import type { Query } from "@/hooks/useApi"
import type { Page, Post } from "@/types/api"

export function PostList({ query, onPage, empty, bookmarked = false, reposted = false }: {
  query: Query<Page<Post>>
  onPage: (page: number) => void
  empty: ReactNode
  bookmarked?: boolean
  reposted?: boolean
}) {
  function reloadAfterRemoval() {
    if ((query.data?.items.length ?? 0) === 1 && query.data && query.data.page > 0) onPage(query.data.page - 1)
    else query.reload()
  }

  return (
    <PagedPanel query={query} onPage={onPage} empty={empty}>
      {(posts) => <div className="grid gap-3">
        {posts.map((post) => <PostCardContainer key={post.id} post={post} bookmarked={bookmarked} reposted={reposted}
          onDelete={reloadAfterRemoval} onRemoveBookmark={bookmarked ? reloadAfterRemoval : undefined}
          onRemoveRepost={reposted ? reloadAfterRemoval : undefined} />)}
      </div>}
    </PagedPanel>
  )
}
