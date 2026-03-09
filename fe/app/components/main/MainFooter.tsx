const FOOTER_LINKS = ["서비스 소개", "이용약관", "개인정보처리방침", "고객센터"] as const;

export default function MainFooter() {
  const currentYear = new Date().getFullYear();

  return (
    <footer className="border-t border-[#e1e7f1] bg-[#fbfcff]">
      <div className="mx-auto flex max-w-[1280px] flex-col gap-2 px-3 pb-20 pt-4 text-[11px] text-[#6f798b] md:flex-row md:items-center md:justify-between md:px-6 md:pb-6 xl:px-7">
        <p>© {currentYear} 소비 프로파일러. All rights reserved.</p>
        <nav aria-label="푸터 링크">
          <ul className="flex flex-wrap items-center gap-x-4 gap-y-1">
            {FOOTER_LINKS.map((linkLabel) => (
              <li key={linkLabel}>
                <a className="hover:text-[#1f2738]" href="#">
                  {linkLabel}
                </a>
              </li>
            ))}
          </ul>
        </nav>
      </div>
    </footer>
  );
}
