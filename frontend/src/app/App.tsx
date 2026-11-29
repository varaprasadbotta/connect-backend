import { lazy, Suspense } from "react"
import { BrowserRouter, Link, Navigate, Outlet, Route, Routes, useLocation } from "react-router-dom"
import { routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { SessionProvider } from "@/app/SessionProvider"
import { EmptyState, LoadingCards } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import {
  AllPostsContainer, BookmarksContainer, ExploreContainer, HashtagContainer, HomeContainer, TrendingContainer,
} from "@/features/feed/FeedContainer"
import { LayoutContainer } from "@/features/layout/LayoutContainer"

const AuthContainer = lazy(() => import("@/features/auth/AuthContainer").then((module) => ({ default: module.AuthContainer })))
const NotificationsContainer = lazy(() => import("@/features/notifications/NotificationsContainer").then((module) => ({ default: module.NotificationsContainer })))
const PostDetailContainer = lazy(() => import("@/features/posts/PostDetailContainer").then((module) => ({ default: module.PostDetailContainer })))
const PostEditorContainer = lazy(() => import("@/features/posts/PostEditorContainer").then((module) => ({ default: module.PostEditorContainer })))
const EditProfileContainer = lazy(() => import("@/features/profile/EditProfileContainer").then((module) => ({ default: module.EditProfileContainer })))
const ProfileContainer = lazy(() => import("@/features/profile/ProfileContainer").then((module) => ({ default: module.ProfileContainer })))
const SearchContainer = lazy(() => import("@/features/search/SearchContainer").then((module) => ({ default: module.SearchContainer })))

function RequireSession() {
  const { session } = useSession()
  const location = useLocation()
  return session ? <Outlet /> : <Navigate replace to={routes.signIn} state={{ from: location.pathname + location.search }} />
}

function NotFound() {
  return <EmptyState title="Page not found"
    action={<Button asChild><Link to={routes.home}>Back to home</Link></Button>} />
}

export function App() {
  return (
    <BrowserRouter>
      <SessionProvider>
        <Suspense fallback={<div className="mx-auto max-w-2xl p-6"><LoadingCards /></div>}>
          <Routes>
            <Route path={routes.signIn} element={<AuthContainer key="sign-in" />} />
            <Route path={routes.register} element={<AuthContainer key="register" registration />} />
            <Route element={<LayoutContainer />}>
              <Route index element={<HomeContainer />} />
              <Route path={routes.explore} element={<ExploreContainer />} />
              <Route path={routes.allPosts} element={<AllPostsContainer />} />
              <Route path={routes.search} element={<SearchContainer />} />
              <Route path={routes.trending} element={<TrendingContainer />} />
              <Route path="/tags/:tag" element={<HashtagContainer />} />
              <Route path="/posts/:postId" element={<PostDetailContainer />} />
              <Route path="/users/:userId/:section?" element={<ProfileContainer />} />
              <Route element={<RequireSession />}>
                <Route path={routes.bookmarks} element={<BookmarksContainer />} />
                <Route path={routes.notifications} element={<NotificationsContainer />} />
                <Route path={routes.compose} element={<PostEditorContainer />} />
                <Route path="/posts/:postId/edit" element={<PostEditorContainer editing />} />
                <Route path={routes.editProfile} element={<EditProfileContainer />} />
              </Route>
              <Route path="*" element={<NotFound />} />
            </Route>
          </Routes>
        </Suspense>
      </SessionProvider>
    </BrowserRouter>
  )
}
