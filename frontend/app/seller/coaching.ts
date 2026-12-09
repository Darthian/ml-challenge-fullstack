const HIGH_UNRESOLVED_QUESTIONS = 3;
const LOW_SALES_COUNT = 5;
const LOW_WEEKLY_REVENUE = 100;

export function sellerCoaching(unresolvedQuestions: number, salesCount: number, weeklyRevenue: number): string | null {
  if (unresolvedQuestions >= HIGH_UNRESOLVED_QUESTIONS)
    return 'Como hacer que la linea suba? Atender todas las preguntas de tus clientes';
  if (salesCount < LOW_SALES_COUNT)
    return 'Como hacer que la linea suba? Pauta con nosotros';
  if (weeklyRevenue < LOW_WEEKLY_REVENUE)
    return 'Como hacer que la linea suba? Sube videos sobre tus otros productos';
  return null;
}