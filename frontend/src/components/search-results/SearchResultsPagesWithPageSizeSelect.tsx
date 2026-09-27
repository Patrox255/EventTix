import SearchResultsPages from "./SearchResultsPages";
import {
  SelectTrigger,
  SelectValue,
  SelectContent,
  SelectItem,
  Select,
} from "../ui/select";

export default function SearchResultsPagesWithPageSizeSelect({
  page,
  setPage,
  totalPages,
  pageSize,
  setPageSize,
}: {
  page: number;
  setPage: (val: number) => void;
  totalPages?: number;
  pageSize: number;
  setPageSize: (val: number) => void;
}) {
  return (
    <SearchResultsPages
      curPage={page}
      setCurPage={setPage}
      totalPages={totalPages}
    >
      <div className="flex items-center gap-2">
        <span className="text-sm text-muted-foreground whitespace-nowrap">
          Show:
        </span>
        <Select
          value={String(pageSize)}
          onValueChange={(val) => setPageSize(Number(val))}
        >
          <SelectTrigger>
            <SelectValue placeholder="10" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="10">10</SelectItem>
            <SelectItem value="20">20</SelectItem>
            <SelectItem value="50">50</SelectItem>
          </SelectContent>
        </Select>
      </div>
    </SearchResultsPages>
  );
}
