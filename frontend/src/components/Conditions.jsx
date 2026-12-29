import {
  CloudFog,
  CloudLightning,
  CloudRain,
  CloudSun,
  Snowflake,
  Sun,
  Cloud,
  Wind,
  Activity,
} from 'lucide-react';
import { readingTime } from '../ports';

const icons = {
  'Clear Sky': Sun,
  'Partly Cloudy': CloudSun,
  Thunderstorm: CloudLightning,
  Foggy: CloudFog,
  Rainy: CloudRain,
  Showers: CloudRain,
  Snow: Snowflake,
};
export default function Conditions({ reading }) {
  const Icon = icons[reading.condition] || Cloud;
  return (
    <>
      <div className="degrees">
        <Icon className="sky" />
        <b>{Math.round(reading.temperature)}°C</b>
        <div>
          <strong>{reading.condition}</strong>
          <span>{readingTime(reading.observedAt)}</span>
        </div>
      </div>
      <div className="details">
        <span>
          <Wind />
          Wind <strong>{reading.windSpeed} km/h</strong>
        </span>
        <span>
          <Activity />
          Wind risk <strong>{reading.riskLevel}</strong>
        </span>
      </div>
      {reading.stormAlert && <div className="warning">Strong winds · Check official warnings</div>}
    </>
  );
}
