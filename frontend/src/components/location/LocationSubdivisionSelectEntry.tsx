import { memo } from "react";
import { SelectItem } from "../ui/select";

const SubdivisionSelectEntry = memo(
  ({ value, name }: { value: string; name: string }) => {
    return (
      <SelectItem value={value}>
        <div className="flex items-center gap-2">
          <div className="w-2 h-2 rounded-full" />
          {name}
        </div>
      </SelectItem>
    );
  },
);

export default SubdivisionSelectEntry;
