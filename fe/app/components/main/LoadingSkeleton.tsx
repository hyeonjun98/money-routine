export default function LoadingSkeleton() {
  return (
    <div className="space-y-3 animate-pulse">
      <div className="h-20 rounded-[12px] bg-white" />
      <div className="h-32 rounded-[12px] bg-white" />
      <div className="grid gap-3 xl:grid-cols-[minmax(0,1.7fr)_minmax(320px,1fr)]">
        <div className="h-[520px] rounded-[12px] bg-white" />
        <div className="h-[520px] rounded-[12px] bg-white" />
      </div>
    </div>
  );
}
