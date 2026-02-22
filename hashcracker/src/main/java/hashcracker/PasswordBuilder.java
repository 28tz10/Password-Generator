package hashcracker;

import java.util.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.UnsupportedEncodingException;

public class PasswordBuilder{

	private final String numbers = "0123456789!@#$%&";
	private final int length;
	private String keyword;

	private ArrayList<CircularBuffer> passwords = new ArrayList<>();

	public ArrayList<String> updatedPasswords = new ArrayList<>();

	/**
	 * Constructor class
	 */
	public PasswordBuilder(int length, String keyword){
		if (keyword.length() > length) throw new IllegalArgumentException("keyword length is longer than password length");
		this.length = length;
		this.keyword = keyword;
	}

	/**
	 * Branching recursive method where we add every possible combination of numerical 
	 * digits and special characters to the word until desired length is reached. 
	 * 
	 * Attempts every numerical digit/special character in every possible 
	 * combination then adds the with digits at the end to circular buffer. 
	 * 
	 * Calls updatePass to rotate buffer and create new combinations. 
	 * 
	 * Example: Generates cat123%
	 */
	public void generatePassBase(){
		System.out.println("Generating base passwords...");
		int numLength = this.length - this.keyword.length();
		generateHelper("", numLength);
	}
	private void generateHelper(String curr, int remLeng){
		if (remLeng == 0) {
			String fullPass = keyword + curr;
			CircularBuffer password = new CircularBuffer(fullPass.length());
            for (int i=0; i<fullPass.length(); i++){
                password.add(fullPass.charAt(i));
            }
            passwords.add(password);
			return;
		}
		for (int i=0; i<numbers.length(); i++) {
			generateHelper(curr + numbers.charAt(i), remLeng - 1);
		}
	}

	/**
	 * For every password in our stored ArrayList of CircularBuffer's,
	 * rotates CircularBuffer, creates new combinations, and stores string output into updatedPasswords
	 * 
	 * Example: Generates %3cat12, 2%3cat1, etc.
	 */
	public void updatePass(){
		System.out.println("Generating updated passwords...");
		for (CircularBuffer password : passwords){
			CircularBuffer temp = password;
			for (int i=0; i<(this.length - this.keyword.length()); i++){
				temp.rotate();
				updatedPasswords.add(temp.toString());
			}
		}
	}

	public String toString(){
		System.out.println("Printing generated passwords...");
		return updatedPasswords.toString() + "\n" + "-Generated " + updatedPasswords.size() + " passwords-";
	}

	public static void main(String[] args){
		PasswordBuilder pb = new PasswordBuilder(9, "apple");
		// PasswordBuilder pb = new PasswordBuilder(10, "applesauces"); // return error
		pb.generatePassBase();
		pb.updatePass();
		System.out.println(pb);
	}
}