package hashcracker;

import java.util.*;

public class CircularBuffer<Item> implements CircularBufferADT<Item>{

	private final int capacity;
	private Item[] array;

	private int numOfElem;
	public int head;
	public int tail;

	/**
	 * Constructor
	 */
	public CircularBuffer(int capacity){
		this.capacity = capacity;
		this.array = (Item[]) new Object[capacity];

		this.numOfElem = 0;
		this.head = 0;
		this.tail = 0;
	}

	/**
	 * Return true if the array is empty
	 * Return false is the array is not empty
	 */
	public boolean isEmpty(){
		return this.numOfElem == 0;
	}

	/**
	 * Return true capacity is reached
	 * Return false if capacity is not reached
	 */
	public boolean capacityReached(){
		return this.numOfElem == this.capacity;
	}

	/**
	 * Return the number of items in the array
	 */
	public int numOfElem(){
		return this.numOfElem;
	}

	/**
	 * Return item at index
	 * Throw error if index is out of bounds
	 */
	public Item getAtIndex(int index){
		if (index < 0 || index >= this.capacity) throw new IndexOutOfBoundsException();
		return this.array[index % this.capacity];
	}

	/**
	 * Return the index of the most recently added item
	 * Return the tail if array is empty
	 */
	public int getMostRecent(){
		if (isEmpty()) return this.tail;
		return ((this.tail - 1) + this.capacity) % this.capacity;
	}

	/**
	 * Add item at the next available index
	 * If the array is full, we overwrite the array from the head
	 */
	public void add(Item item){
		// if array is full, increment the head (due to overwriting)
		if (capacityReached()){
			this.head = (this.head + 1) % this.capacity;
		// otherwise, increment number of elements
		}else{
			this.numOfElem++;
		}
		// add item at the tail
		this.array[this.tail] = item;
		// increment the tail
		this.tail = (this.tail + 1) % this.capacity;
	}

	/**
	 * Remove item at the last filled index
	 * Throw error if array is empty
	 */
	public void remove(){
		if (isEmpty()) throw new IllegalStateException("Buffer is empty");
		// decrement the tail
		this.tail = ((this.tail - 1) + this.capacity) % this.capacity;
		this.array[tail] = null;
		this.numOfElem--;
	}

	/**
	 * Shifts all elements in array forward by one (or specified distance)
	 */
	public void rotate(){
		if (isEmpty()) throw new IllegalStateException("Buffer is empty");
		this.head = (this.head - 1 + this.capacity) % this.capacity;
		this.tail = (this.tail - 1 + this.capacity) % this.capacity;
	}

	public void rotate(int distance){
		if (isEmpty()) throw new IllegalStateException("Buffer is empty");
		this.head = (this.head - distance) % this.capacity;
		this.tail = (this.tail - distance) % this.capacity;
	}

	/**
	 * Return a string representation of the array.
	 * 
	 * Temporary format: Elements are separated by a comma and a space
	 * and contained between brackets
	 * 
	 * 	If an element in the array is at the head or tail index,
	 * 	we indicate using (H), (T), or (H&T)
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
	public String toDetailedString(){
		String s = "";
		for (int i=0; i<this.capacity; i++){
			int index = (this.head + i) % this.capacity;
			s += this.array[index];
			if (index == this.head && index == this.tail){
				s += " (H&T)";
			}else if (index == this.head){
				s += " (H)";
			}else if (index == this.tail){
				s += " (T)";
			}
			if (i<this.capacity-1){
				s += ", ";
			}
		}
		return "[" + s + "]";
	}

	public String toString(){
		String s = "";
		for (int i=0; i<this.capacity; i++){
			int index = (this.head + i) % this.capacity;
			s += this.array[index];
		}
		return s;
	}

	public static void main(String[] args){
		CircularBuffer cb = new CircularBuffer(3);

		// System.out.println(cb.isEmpty()); // return true
		// System.out.println(cb.numOfElem()); // return 0
		// // System.out.println(cb.getAtIndex(-5)); // return error
		// System.out.println(cb.getAtIndex(2)); // return null
		System.out.println(cb);

		cb.add("apple");
		// System.out.println(cb.isEmpty()); // return false
		System.out.println(cb);
		// System.out.println(cb.getAtIndex(cb.head)); // print apple
		// System.out.println(cb.getMostRecent()); // print apple
		// System.out.println(cb.getAtIndex(cb.tail)); // print null
		// System.out.println(cb.numOfElem()); // print 1

		cb.add(1);
		System.out.println(cb.toDetailedString());
		// System.out.println(cb.getAtIndex(cb.head)); // print apple
		// System.out.println(cb.getMostRecent()); // print 1
		// System.out.println(cb.getAtIndex(cb.tail)); // print null
		// System.out.println(cb.numOfElem()); // print 2
		
		cb.add(2);
		System.out.println(cb.toDetailedString());
		// System.out.println(cb.getAtIndex(cb.head)); // print apple
		// System.out.println(cb.getMostRecent()); // print 2
		// System.out.println(cb.getAtIndex(cb.tail)); // print apple
		// System.out.println(cb.numOfElem()); // print 3

		cb.add(3);
		System.out.println(cb.toDetailedString());
		// System.out.println(cb.getAtIndex(cb.head)); // print 1
		// System.out.println(cb.getMostRecent()); // print 3
		// System.out.println(cb.getAtIndex(cb.tail)); // print 1
		// System.out.println(cb.numOfElem()); // print 3

		// cb.add(4);
		// System.out.println(cb.toDetailedString());

		cb.rotate();
		System.out.println(cb.toDetailedString());
		// System.out.println(cb.getAtIndex(cb.head)); // print 2
		// System.out.println(cb.getAtIndex(cb.tail)); // print 2

		cb.rotate(-5);
		System.out.println(cb.toDetailedString());
		// System.out.println(cb.getAtIndex(cb.head)); // print 1
		// System.out.println(cb.getAtIndex(cb.tail)); // print 1

		// cb.rotate(9);
		// System.out.println(cb.toDetailedString());
		// // System.out.println(cb.getAtIndex(cb.head)); // print 3
		// // System.out.println(cb.getAtIndex(cb.tail)); // print 3

		// cb.remove();
		// System.out.println(cb.toDetailedString());
		// cb.remove();
		// System.out.println(cb.toDetailedString());
		// // System.out.println(cb.getAtIndex(cb.head)); // print 3
		// // System.out.println(cb.getAtIndex(cb.tail)); // print null

		// CircularBuffer test = new CircularBuffer(5);
		// test.add("apple");
		// test.add(256);
		// System.out.println(test.getMostRecent());
		// System.out.println(test.getAtIndex(4));
		// System.out.println(test.toDetailedString());
		// System.out.println(test);
		// test.rotate();
		// System.out.println(test.toDetailedString());
		// System.out.println(test);
	}
}