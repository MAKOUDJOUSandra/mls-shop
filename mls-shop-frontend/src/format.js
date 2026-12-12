/** Formats an amount for the screen: 22.9 becomes "22.90 €". */
export const money = (value) => `${Number(value).toFixed(2)} €`;