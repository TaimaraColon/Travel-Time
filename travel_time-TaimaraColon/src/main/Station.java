package main;

/**
 * This is the Station Class.
 * 
 * @author Taimara Colón 
 */
public class Station {
	
	private Pair<String, Integer> stationPair;
	
	/**
	 * Constructs a station. Will use a pair to create it.
	 * 
	 * @param name first element of the station pair. The name of the station.
	 * @param dist second element of the station pair. The distance of the station.
	 */
	public Station(String name, int dist) {
		 stationPair = new Pair<>(name, dist);
	}
	
	/**
	 * Returns the city name.
	 * 
	 * @return the first element of the pair
	 */
	public String getCityName() {
		return stationPair.getFirstElement();	
	}
	
	/**
	 * Sets the city name.
	 * 
	 * @param cityName value to set it to
	 */
	public void setCityName(String cityName) {
		this.stationPair.setFirstElement(cityName);
	}
	
	/**
	 * Returns the distance.
	 * 
	 * @return the second element of the pair
	 */
	public int getDistance() {
		return this.stationPair.getSecondElement();
	}
	
	/**
	 * Sets the distance.
	 * 
	 * @param distance value to set it to
	 */
	public void setDistance(int distance) {
		this.stationPair.setSecondElement(distance);
	}
	
	/**
	 * Compares this station to the parameter object.
	 * The parameter is a Station object that has the same city name and same distance as this object.
	 * 
	 * @param obj object to compare this station to
	 * @return true if the city name and distance match
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Station other = (Station) obj;
		return this.getCityName().equals(other.getCityName()) && this.getDistance() == other.getDistance();
	}
	
	/**
	 * Creates a string representation for the station pair.
	 * 
	 * @return a string in the from (cityName, dist)
	 */
	@Override
	public String toString() {
		return "(" + this.getCityName() + ", " + this.getDistance() + ")";
	}
	
	/**
	 * Class that creates a pair of objects of not necessarily the same type.
	 * 
	 * @param <T1> type of the first element of the pair
	 * @param <T2> type of the second element of the pair
	 */
	private static class Pair<T1, T2> {
		private T1 firstElement;
		private T2 secondElement;
		/**
		 * Constructs a pair with the parameters given.
		 * 
		 * @param t1 the first element for the pair
		 * @param t2 the second element for the pair
		 */
		public Pair(T1 t1, T2 t2) {
			this.firstElement = t1;
			this.secondElement = t2;
		}
		/**
		 * Returns the first element of the pair.
		 * 
		 * @return the first element of the pair
		 */
		public T1 getFirstElement() {
			return firstElement;
		}
		/**
		 * Sets the first element of the pair.
		 * 
		 * @param firstElement value to set it to
		 */
		public void setFirstElement(T1 firstElement) {
			this.firstElement = firstElement;
		}
		/**
		 * Returns the second element of the pair.
		 * 
		 * @return the second element of the pair.
		 */
		public T2 getSecondElement() {
			return secondElement;
		}
		/**
		 * Sets the second element of the pair.
		 * 
		 * @param secondElement value to set it to
		 */
		public void setSecondElement(T2 secondElement) {
			this.secondElement = secondElement;
		}
	}
	

}
