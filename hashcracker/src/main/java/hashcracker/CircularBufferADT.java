package hashcracker;

public interface CircularBufferADT<Item>{

	/**
	 * Return true if the array is empty
	 * Return false is the array is not empty
	 */
	public abstract boolean isEmpty();

	/**
	 * Return true capacity is reached
	 * Return false if capacity is not reached
	 */
	public abstract boolean capacityReached();

	/**
	 * Return the number of items in the array
	 */
	public abstract int numOfElem();

	/**
	 * Return item at index
	 * Throw error if index is out of bounds
	 */
	public abstract Object getAtIndex(int index);

	/**
	 * Return the index of the most recently added item
	 * Return the tail if array is empty
	 */
	public abstract int getMostRecent();

	/**
	 * Put item at the next available index
	 * If the array is full, we overwrite the array from the head
	 */
	public abstract void add(Item item);

	/**
	 * Remove item at the last filled index
	 * Throw error if array is empty
	 */
	public abstract void remove();

	/**
	 * Shifts all elements in array forward by one (or specified distance)
	 */
	public abstract void rotate();
	public abstract void rotate(int distance);

	/**
	 * Return a detailed string representation of the array.
	 * 
	 * If an element in the array is at the head or tail index,
	 * we indicate using (H), (T), or (H&T)
	 * 
	 * Example:
	 * 
	 * 		An empty array
	 * 		this.toString() -> "[]"
	 * 
	 * 		An array with three elements:
	 * 		this.add("hi");
	 * 		this.add("hola");
	 * 		this.add("bonjour");
	 * 
	 * 		Here, "hi" is at the head and "bonjour" is at the tail
	 * 
	 * 		this.toString() -> "["hi (H)", "hola", "bonjour (T)"]
	 * 
	 */
	public abstract String toDetailedString();

	/**
	 * Return a simplified string representation of the array.
	 */
	public abstract String toString();

}