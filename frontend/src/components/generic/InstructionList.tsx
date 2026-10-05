import type { ReactNode } from "react";

export type Instruction = {
  title: string;
  description?: string;
  icon?: ReactNode;
};

type InstructionListProps = {
  title?: string;
  instructions: Instruction[];
};

export function InstructionList({ title, instructions }: InstructionListProps) {
  return (
    <div className="rounded-lg border bg-card p-4">
      {title && <h3 className="mb-4 font-semibold">{title}</h3>}

      <ol className="space-y-4">
        {instructions.map((instruction, index) => (
          <li key={index} className="flex gap-3">
            <div className="flex size-6 shrink-0 items-center justify-center rounded-full bg-primary text-xs font-medium text-primary-foreground">
              {instruction.icon ?? index + 1}
            </div>

            <div className="min-w-0">
              <p className="text-sm font-medium">{instruction.title}</p>

              {instruction.description && (
                <p className="mt-0.5 text-xs text-muted-foreground">
                  {instruction.description}
                </p>
              )}
            </div>
          </li>
        ))}
      </ol>
    </div>
  );
}
