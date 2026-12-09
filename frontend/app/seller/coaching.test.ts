import { describe, expect, it } from 'vitest';
import { sellerCoaching } from './coaching';

describe('sellerCoaching', () => {
  it('prioritizes unresolved buyer questions', () => {
    expect(sellerCoaching(3, 1, 10)).toBe('Como hacer que la linea suba? Atender todas las preguntas de tus clientes');
  });

  it('suggests advertising when sales volume is low', () => {
    expect(sellerCoaching(2, 4, 500)).toBe('Como hacer que la linea suba? Pauta con nosotros');
  });

  it('suggests product videos when weekly revenue is low', () => {
    expect(sellerCoaching(0, 5, 99)).toBe('Como hacer que la linea suba? Sube videos sobre tus otros productos');
  });

  it('does not show guidance when all metrics meet thresholds', () => {
    expect(sellerCoaching(0, 5, 100)).toBeNull();
  });
});