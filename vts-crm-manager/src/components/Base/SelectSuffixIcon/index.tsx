type IProps = {
  disabled?: boolean
  opacity?: number
  style?: React.CSSProperties
}
export default function SelectSuffixIcon({ disabled, opacity, style }: IProps) {
  return (
    <svg
      width={16}
      height={16}
      viewBox="0 0 16 16"
      fill="none"
      aria-hidden="true"
      style={{
        display: 'inline-block',
        color: 'var(--color-text-weak, #94a3b8)',
        opacity: disabled ? 0.45 : opacity ?? 0.85,
        ...style
      }}
    >
      <path d="M4.25 6.25L8 10L11.75 6.25" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}
