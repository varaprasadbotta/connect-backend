export const routes = {
  home: "/",
  explore: "/explore",
  allPosts: "/posts",
  search: "/search",
  bookmarks: "/bookmarks",
  notifications: "/notifications",
  trending: "/trending",
  compose: "/compose",
  signIn: "/sign-in",
  register: "/register",
  editProfile: "/settings/profile",
  post: (id: number) => "/posts/" + id,
  editPost: (id: number) => "/posts/" + id + "/edit",
  user: (id: number, tab?: "reposts" | "followers" | "following") => "/users/" + id + (tab ? "/" + tab : ""),
  hashtag: (tag: string) => "/tags/" + encodeURIComponent(tag),
}

export function routeId(value?: string): number | null {
  if (!value || !/^[1-9]\d*$/.test(value)) return null
  const id = Number(value)
  return Number.isSafeInteger(id) ? id : null
}
