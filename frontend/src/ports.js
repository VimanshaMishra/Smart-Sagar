export const ports = [
  ['Mumbai', 'Maharashtra', 19.076, 72.8777],
  ['Chennai', 'Tamil Nadu', 13.0827, 80.2707],
  ['Kochi', 'Kerala', 9.9312, 76.2673],
  ['Panaji', 'Goa', 15.49, 73.82],
  ['Visakhapatnam', 'Andhra Pradesh', 17.6868, 83.2185],
  ['Porbandar', 'Gujarat', 21.6417, 69.6293],
  ['Kolkata', 'West Bengal', 22.5726, 88.3639],
  ['Thoothukudi', 'Tamil Nadu', 8.7642, 78.1348],
].map(([name, state, lat, lng]) => ({ name, state, lat, lng }));
export const formatDate = (value, options) =>
  new Intl.DateTimeFormat('en-IN', { ...options, timeZone: 'Asia/Kolkata' }).format(new Date(value));
export const readingTime = (value) =>
  formatDate(value, { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' }) + ' IST';
export const feedDate = (date) => formatDate(date, { day: 'numeric', month: 'short', year: 'numeric' });
