import { Search } from "lucide-react";
import Image from "next/image";

type HeaderNavId = "home" | "diagnosis" | "autopsy" | "chatbot";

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
                alt="소비 프로파일러 로고"
                className="object-contain"
                fill
                priority
                sizes="32px"
                src="/MR_Logo.png"
              />
            </span>
            <p className="text-[14px] font-semibold text-[#1f2738]">소비 프로파일러</p>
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
              className={navItemClass("diagnosis")}
              href="#"
            >
              체질 진단
            </a>
            <a
              className={navItemClass("autopsy")}
              href="#"
            >
              소비 부검
            </a>
            <a
              className={navItemClass("chatbot")}
              href="#"
            >
              AI 상담
            </a>
          </nav>
        </div>

        <div className="flex items-center gap-3">
          <div className="hidden h-8 w-[280px] items-center gap-1.5 rounded-[8px] bg-[#f1f3f5] px-3 text-[12px] text-[#6b7280] lg:flex xl:w-[340px]">
            <Search aria-hidden="true" className="h-3.5 w-3.5 text-[#8a94a7]" strokeWidth={2} />
            <span>소비 내역 검색</span>
          </div>
          <button
            className="rounded-lg bg-(--brand) px-3 py-1.5 text-md font-semibold text-white"
            type="button"
          >
            내 프로필
          </button>
        </div>
      </div>
    </header>
  );
}
