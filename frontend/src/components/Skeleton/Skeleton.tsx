import './Skeleton.css';

interface SkeletonProps {
  width?: string | number;
  height?: string | number;
  variant?: 'text' | 'circle' | 'rect';
}

function Skeleton({ width, height, variant = 'text' }: SkeletonProps) {
  const style: React.CSSProperties = {};

  if (width) {
    style.width = typeof width === 'number' ? `${width}px` : width;
  }
  if (height) {
    style.height = typeof height === 'number' ? `${height}px` : height;
  }

  if (variant === 'circle') {
    const size = width || height || 40;
    style.width = typeof size === 'number' ? `${size}px` : size;
    style.height = typeof size === 'number' ? `${size}px` : size;
    style.borderRadius = '50%';
  }

  return (
    <div
      className={`skeleton skeleton--${variant}`}
      style={style}
      aria-hidden="true"
    />
  );
}

export default Skeleton;
