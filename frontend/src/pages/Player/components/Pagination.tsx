import './Pagination.css';

interface Props {
  currentPage: number;
  totalPages: number;
  onPageChange: (page: number) => void;
}

function Pagination({ currentPage, totalPages, onPageChange }: Props) {
  if (totalPages <= 1) return null;

  const pages: (number | string)[] = [];
  for (let i = 0; i < totalPages; i++) {
    if (i === 0 || i === totalPages - 1 || Math.abs(i - currentPage) <= 1) {
      pages.push(i);
    } else if (pages[pages.length - 1] !== '...') {
      pages.push('...');
    }
  }

  return (
    <div className="pagination">
      <button className="page-btn" disabled={currentPage === 0} onClick={() => onPageChange(currentPage - 1)}>
        &lt;
      </button>
      {pages.map((p, idx) =>
        typeof p === 'string' ? (
          <span key={`dots-${idx}`} className="page-dots">...</span>
        ) : (
          <button key={p} className={`page-btn ${p === currentPage ? 'active' : ''}`} onClick={() => onPageChange(p)}>
            {p + 1}
          </button>
        )
      )}
      <button className="page-btn" disabled={currentPage >= totalPages - 1} onClick={() => onPageChange(currentPage + 1)}>
        &gt;
      </button>
    </div>
  );
}

export default Pagination;
