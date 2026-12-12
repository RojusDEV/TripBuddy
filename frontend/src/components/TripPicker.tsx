import type { Trip } from "../types";

type Props = {
    trips: Trip[];
    tripId: string;
    onTripChange: (tripId: string) => void;
};

const TripPicker = ({ trips, tripId, onTripChange }: Props) => {
    return (
        <section className="card">
            <div className="form-row">
                <span className="form-row__label">Kelionė</span>
                <select
                    className="form-row__input"
                    value={tripId}
                    onChange={(e) => onTripChange(e.target.value)}
                >
                    <option value="">– pasirinkite –</option>
                    {trips.map((trip) => (
                        <option key={trip.id} value={trip.id}>
                            {trip.name}
                        </option>
                    ))}
                </select>
            </div>
        </section>
    );
};

export default TripPicker;
