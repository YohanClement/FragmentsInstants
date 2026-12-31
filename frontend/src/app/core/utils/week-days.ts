function toIsoDate(date: Date): string {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}

export function weekDays(today: Date): string[] {
  const days: string[] = [];
  for (let i = 0; i < 7; i++) {
    const day = new Date(today);
    const daysSinceMonday = (today.getDay() + 6) % 7;
    day.setDate((today.getDate() - daysSinceMonday) + i);
    days.push(toIsoDate(day));
  }
  return days;
}