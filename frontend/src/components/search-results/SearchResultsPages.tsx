import { useEffect, useMemo, type ReactNode } from "react";
import { Card } from "../ui/card";
import FunctionalButton from "../FunctionalButton";

const tryAddPage = (
  pageToAdd: number,
  totalPages: number,
  curPages: number[],
) =>
  pageToAdd > 0 &&
  pageToAdd <= totalPages &&
  !curPages.includes(pageToAdd) &&
  curPages.push(pageToAdd);

export default function SearchResultsPages({
  curPage,
  setCurPage,
  totalPages,
  children,
}: {
  totalPages?: number;
  curPage: number;
  setCurPage: (page: number) => void;
  children?: ReactNode;
}) {
  const pagesElems = useMemo(() => {
    if (totalPages === undefined) return [];
    const differences = [-curPage + 1, -2, -1, 0, 1, 2, totalPages - curPage];
    const pages: number[] = [];
    differences.forEach((diff) =>
      tryAddPage(curPage + diff, totalPages, pages),
    );
    return pages;
  }, [curPage, totalPages]);

  useEffect(() => {
    console.log(`curPage: ${curPage}, totalPages: ${totalPages}`);
    if (curPage > totalPages!) setCurPage(totalPages!);
  }, [curPage, totalPages, setCurPage]);

  return (
    <Card className="bg-background/40 flex flex-row justify-center items-center p-4">
      {pagesElems.length === 0 || totalPages === undefined
        ? null
        : pagesElems
            .map((page) => ({
              page,
              isCurrent: page === curPage,
            }))
            .map(({ page, isCurrent }) => (
              <FunctionalButton
                key={page}
                onClick={isCurrent ? undefined : () => setCurPage(page)}
                disabled={isCurrent}
                variant="ghost"
              >
                {page}
              </FunctionalButton>
            ))}
      {children}
    </Card>
  );
}
