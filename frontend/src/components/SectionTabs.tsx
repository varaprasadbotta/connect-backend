import { Link } from "react-router-dom"

export function SectionTabs({ label, tabs }: {
  label: string
  tabs: { label: string; to: string; selected: boolean }[]
}) {
  return (
    <nav aria-label={label} className="section-tabs">
      {tabs.map((tab) => (
        <Link key={tab.to} to={tab.to} aria-current={tab.selected ? "page" : undefined}
          className={tab.selected ? "section-tab selected" : "section-tab"}>
          {tab.label}
        </Link>
      ))}
    </nav>
  )
}
