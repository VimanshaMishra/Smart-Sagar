import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: Number(__ENV.VUS || 10), duration: __ENV.DURATION || '20s',
  thresholds: { http_req_failed: ['rate<0.01'], http_req_duration: ['p(95)<300'] }
};

export default function () {
  const r = http.get('http://api:8080/api/species?size=5&page=0&type=FISH');
  check(r, { 'valid species page': res => res.status === 200 && Array.isArray(res.json('species')) });
  sleep(0.2);
}
