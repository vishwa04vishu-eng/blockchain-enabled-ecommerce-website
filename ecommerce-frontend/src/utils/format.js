export function formatPrice(n) {
  if (n === null || n === undefined) return '0.00'
  const num = typeof n === 'number' ? n : parseFloat(n)
  return isNaN(num) ? '0.00' : num.toFixed(2)
}

