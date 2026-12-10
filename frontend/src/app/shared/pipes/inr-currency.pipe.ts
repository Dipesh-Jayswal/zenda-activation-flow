import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'inrCurrency',
  standalone: true
})
export class InrCurrencyPipe implements PipeTransform {
  transform(value: number | string | null | undefined, currency = 'INR'): string {
    const numeric = typeof value === 'string' ? Number(value) : value;
    if (numeric === null || numeric === undefined || Number.isNaN(numeric)) {
      return '₹ 0';
    }

    const formatted = new Intl.NumberFormat('en-IN', {
      maximumFractionDigits: 0
    }).format(numeric);

    const symbol = currency === 'INR' ? '₹' : currency;
    return `${symbol} ${formatted}`;
  }
}
