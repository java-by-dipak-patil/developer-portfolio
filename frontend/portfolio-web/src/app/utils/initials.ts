/** "Dipak P. Hiwarkar" -> "DH" (first and last word), "Nafura" -> "NA" */
export function initials(text: string): string {
  const words = text.trim().split(/\s+/).filter(word => /^[A-Za-z0-9]/.test(word));
  if (words.length === 0) {
    return '?';
  }
  if (words.length === 1) {
    return words[0].slice(0, 2).toUpperCase();
  }
  return (words[0][0] + words[words.length - 1][0]).toUpperCase();
}
