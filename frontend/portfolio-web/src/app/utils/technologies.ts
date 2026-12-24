/** "Java, Spring Boot, " -> ["Java", "Spring Boot"] */
export function splitTechnologies(value: string | null): string[] {
  return (value ?? '')
    .split(',')
    .map(tech => tech.trim())
    .filter(tech => tech.length > 0);
}
