import type { ComponentPropsWithRef } from "react";

export default function Logo(props: ComponentPropsWithRef<"svg">) {
  return (
    <svg
      version="1.2"
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 1024 1024"
      width="256"
      height="256"
      fill="none"
      {...props}
    >
      <rect width="1024" height="1024" rx="220" fill="#04172F" />
      <path d="M330 310 L390 350 L435 485 L400 465 L330 400 Z" fill="#8B5CF6" />
      <path d="M694 310 L634 350 L589 485 L624 465 L694 400 Z" fill="#8B5CF6" />
      <g
        stroke="#1EEFFE"
        stroke-width="26"
        stroke-linejoin="round"
        stroke-linecap="round"
      >
        <path d="M300 250 L415 328 L470 470" />
        <path d="M300 250 L300 405 L400 497" />
        <path d="M724 250 L609 328 L554 470" />
        <path d="M724 250 L724 405 L624 497" />
        <path d="M470 470 Q512 448 554 470" />
        <path d="M400 497 C365 520 360 560 360 610 L360 675 L460 760 L564 760 L664 675 L664 610 C664 560 659 520 624 497" />
        <path d="M399 565 L465 605 L559 605 L625 565" />
        <path d="M375 630 L455 670 L470 705" />
        <path d="M649 630 L569 670 L554 705" />
      </g>
    </svg>
  );
}
