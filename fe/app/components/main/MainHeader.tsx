import { Search } from "lucide-react";
import Image from "next/image";

type HeaderNavId = "home" | "insights" | "subscriptions" | "cards";

interface MainHeaderProps {
  activeNav?: HeaderNavId;
}

export default function MainHeader({ activeNav = "home" }: MainHeaderProps) {
  const navItemClass = (navId: HeaderNavId) =>
    activeNav === navId
      ? "!font-bold !text-black"
      : "text-[#6f798b] hover:text-[#1f2738]";

  return (
    <header className="sticky top-0 z-40 bg-white/95 backdrop-blur supports-[backdrop-filter]:bg-white/85">
      <div className="flex w-full flex-wrap items-center justify-between gap-3 px-8 py-2.5">
        <div className="flex items-center gap-5">
          <div className="flex items-center">
            <span className="relative inline-flex h-8 w-8 shrink-0">
              <Image
                alt={"\uBA38\uB2C8\uB8E8\uD2F4 \uB85C\uACE0"}
                className="object-contain"
                fill
                priority
                sizes="32px"
                src="/MR_Logo.png"
              />
            </span>
            <p className="text-[14px] font-semibold text-[#1f2738]">{"\uBA38\uB2C8\uB8E8\uD2F4"}</p>
          </div>
          <nav className="hidden items-center gap-4 text-[13px] font-medium text-[#6f798b] md:flex">
            {activeNav === "home" ? (
              <span aria-current="page" className={navItemClass("home")}>
                {"\uD648"}
              </span>
            ) : (
              <a className={navItemClass("home")} href="#">
                {"\uD648"}
              </a>
            )}
            <a
              className={navItemClass("insights")}
              href="#"
            >
              {"\uC18C\uBE44 \uC778\uC0AC\uC774\uD2B8"}
            </a>
            <a
              className={navItemClass("subscriptions")}
              href="#"
            >
              {"\uAD6C\uB3C5 \uAD00\uB9AC"}
            </a>
            <a
              className={navItemClass("cards")}
              href="#"
            >
              {"\uB0B4 \uCE74\uB4DC"}
            </a>
          </nav>
        </div>

        <div className="flex items-center gap-3">
          <div className="hidden h-8 w-[280px] items-center gap-1.5 rounded-[8px] bg-[#f1f3f5] px-3 text-[12px] text-[#6b7280] lg:flex xl:w-[340px]">
            <Search aria-hidden="true" className="h-3.5 w-3.5 text-[#8a94a7]" strokeWidth={2} />
            <span>{"\uC18C\uBE44/\uAD6C\uB3C5 \uD0A4\uC6CC\uB4DC \uAC80\uC0C9"}</span>
          </div>
          <button
            className="rounded-lg bg-(--brand) px-3 py-1.5 text-md font-semibold text-white"
            type="button"
          >
            {"\uB0B4 \uBD84\uC11D"}
          </button>
        </div>
      </div>
    </header>
  );
}
