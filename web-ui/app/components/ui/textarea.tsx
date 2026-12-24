import * as React from "react"

import { cn } from "~/lib/utils"

function Textarea({ className, ...props }: React.ComponentProps<"textarea">) {
  return (
    <textarea
      data-slot="textarea"
      className={cn(
        "border-outline placeholder:text-on-surface-subtle focus-visible:border-outline-strong aria-invalid:border-destructive flex field-sizing-content min-h-16 w-full rounded-lg border bg-surface-pill px-3 py-2 text-base transition-colors outline-none focus-visible:ring-1 focus-visible:ring-ring/40 disabled:cursor-not-allowed disabled:opacity-50 md:text-sm",
        className
      )}
      {...props}
    />
  )
}

export { Textarea }
