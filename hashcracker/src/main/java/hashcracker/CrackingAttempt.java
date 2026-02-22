package hashcracker;

import java.util.ArrayList;
import java.util.Arrays;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.UnsupportedEncodingException;
import java.util.Scanner;
import java.util.HashSet;



public class CrackingAttempt{
	private int length;
	private HashSet<String> wordlist;
	private String target;
	private byte[] targetArray;
	private CircularBuffer combinations;

	private final String numbers = "0123456789";
	private final String numAndSym = "0123456789!@#$%&";

	private boolean targetFound = false;
	private String plaintext = null;
	public int numCombinations = 0;
	private String hashingAlgorithm = "SHA-256"; // may add functionality to allow the user to change this later :(
	private boolean isHash; 



	// class constructor
	public CrackingAttempt(int length, HashSet<String> wordlist, String target, boolean isHash){
		this.length = length;
		this.wordlist = wordlist;
		this.target = target;
		this.isHash = isHash;

		combinations = new CircularBuffer(length);

		if (isHash == false){
			try{
				targetArray = computeHash(convertToBytes(target));
			}

			catch(UnsupportedEncodingException | NoSuchAlgorithmException e){ //multicatch block
				System.err.println(e.getMessage());
			}

		}
		
		else{
			targetArray = hexStringtoBytes(target); //target should already be a hash
		}

	}


	/**
	 * Iterates through the wordlist, calling generateHelper on each valid word. 
	 * @return plaintext, if match is found, "No match found" if not found
	 */

	public String generate(){
		for(String word : wordlist){
			if (word.length() > this.length){
				continue;
			}
			if(!targetFound){
				int numLength = length-word.length();
				generateHelper(word, "", numLength);
			}
		}
		if (plaintext.equals(null) || targetFound == false){
			return "No match found";
		}

		return "plaintext found: " + plaintext;
	}

	/**
	 * Branching recursive method where we add every possible combination of numberical digits to the word until desired length is reached.
	 * Attempts every digit in every possible combination then adds the with digits at the end to circular buffer. Calls generateMutations to 
	 * rotate buffer and create new combinations. Ex: this method produces cat123, generateMutations creates 3cat12, etc.
	 */
	private void generateHelper(String word, String curr, int remLeng){
		if(targetFound){
			return;
		}
		if (remLeng == 0) {
			String fullPass = word + curr;
            for (int i=0; i<fullPass.length(); i++){
                combinations.add(fullPass.charAt(i));
            }
            generateMutations(word.length());
			return;
		}
		for (int i=0; i<numbers.length(); i++) {
			if(targetFound){
				return;
			}
			generateHelper(word, curr + numbers.charAt(i), remLeng - 1);
		}
	}


	/**
	 * Method very similar to generate except for combinations with symbols. 
	 */

	public String generateSym(){
		for(String word : wordlist){
			if (word.length() > this.length){
				continue;
			}
			if(!targetFound){
				int numLength = length-word.length();
				generateWithSym(word, "", numLength);
			}
		}
		if (plaintext.equals(null) || targetFound == false){
			return "No match found";
		}
		return "plaintext found: " + plaintext;
	}

	/**
	 * Branching recursive method similar to generate helper, except with the numAndSym private string.
	 */
	private void generateWithSym(String word, String curr, int remLeng){
		if(targetFound){
			return;
		}
		if (remLeng == 0) {
			String fullPass = word + curr;
            for (int i=0; i<fullPass.length(); i++){
                combinations.add(fullPass.charAt(i));
            }
            generateMutations(word.length());
			return;
		}
		for (int i=0; i<numAndSym.length(); i++) {
			if(targetFound){
				return;
			}
			generateWithSym(word, curr + numAndSym.charAt(i), remLeng - 1);
		}
	}


	/**
	 * Checks if the current combination is the correct one by running hashComparison,
	 * if not, rotate the buffer to create a different combination.
	 * We only rotate until the word is at the end of the combination.
	 */
	private void generateMutations(int wordLength){
		for (int i=0; i<=(length-wordLength); i++){

			//System.out.println(plaintext); // we used this to show the combinations as they were generating

			numCombinations += 1;
			plaintext = combinations.toString();
			hashComparison();

			if(targetFound){
				return;
			}

			combinations.rotate();
		}
	}


	/**
	 * The digest method for the built in MessageDigestClass only operates on byte arrays. We first convert the plaintext to a byte array,
	 * then run the digest method on it. if the two arrays are equal that means the plaintext is the right one! 
	 */

	public void hashComparison(){
			try{
				byte[] hash = computeHash(convertToBytes(plaintext));
				if (Arrays.equals(hash, targetArray)){
					targetFound = true;
				}
			}

			catch(UnsupportedEncodingException | NoSuchAlgorithmException e){ //multicatch block
				System.err.println(e.getMessage());

				
			}
	}

	/**
	 * @param original plaintext or other text to convert to the byte array
	 * @return byte array for the plaintext 
	 * 
	 * References:
	 * https://www.w3schools.com/java/ref_string_getbytes.asp
	 * 
	 */
	private byte[] convertToBytes(String original) throws java.io.UnsupportedEncodingException {
		// encoding strings into byte arrays using standard UTF-8 encoding
		return original.getBytes("UTF-8");
	}

	/**
	 * Performs hash computation on provided byte array. 
	 * 
	 * @param originalArray byte array of data (string) you would like to hash
	 * @return hashed byte array 
	 * References:
	 * https://docs.oracle.com/javase/8/docs/api/java/security/MessageDigest.html
	 * 
	 */
	private byte[] computeHash(byte[] originalArray) throws java.security.NoSuchAlgorithmException{
		MessageDigest md = MessageDigest.getInstance(hashingAlgorithm); 
		return md.digest(originalArray);
	}



	/**
	 * Converts a hex string representation of a hashed value to a byte array. Uses binary shifting. Since one hex character is 4 bits and 
	 * one byte is 8 bits, we need to process two hex characters at once. The each base-16 character is converted to an integer. The first 
	 * we perform a binary shift on the first integer (logically equivalent to multiplying by 16 (2^4, 4 bits!) , moving the value "up a place" like 2*10 --> 20)
	 * except for base 16. Then we just add the integer representation of the next hex character to that value. Then we typecast the integer to a byte
	 * Ex: 4F = 4*16+15 = 79
	 * 
	 * @param hex the hex string for the hash (from outside generator)
	 * @return the byte array from the hex string
	 * 
	 * References:
	 * https://docs.oracle.com/javase/tutorial/java/nutsandbolts/op3.html
	 * https://www.wikihow.com/Convert-from-Decimal-to-Hexadecimal
	 * https://www.w3schools.com/java/ref_keyword_byte.asp
	 * https://www.geeksforgeeks.org/converting-integer-data-type-to-byte-data-type-using-typecasting-in-java/
	 * 
	 */

	private byte[] hexStringtoBytes(String hex){
		int length = hex.length();
		byte[] data = new byte[length/2];
		for (int i=0; i < length; i+= 2){
			data[i/2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4) + Character.digit(hex.charAt(i+1), 16));
		}
		return data;
	}



	public static void main(String[] args){

		// In order to run:
		// 1. cd final-project/hashcracker/src/main/java/hashcracker
		// 2. javac -d bin *.java
		// 3. java -cp bin hashcracker/CrackingAttempt


		WebScraper web = new WebScraper();

		Scanner scanner = new Scanner(System.in);

		System.out.println("Select a mode (type 1 or 2)! \n[1] Create your own password, generate hash, and then crack! \n[2] Provide a hash and crack!");
		String mode = scanner.nextLine();


		while (!mode.equals("1") && !mode.equals("2")){
			System.out.println("Must pick either 1 or 2!");
			mode = scanner.nextLine();
		}

		if (mode.equals("1")){
			System.out.println("Your password must contain a word from a website, and must be within the HTML of a website!");
			System.out.println("By default, our webscraper checks the <p> tag, but any other HTML tag works. Keep track of the website and tag!");
			System.out.println("Enter the password:");
			String pass = scanner.nextLine();
			web.newLink();
			System.out.println("\nWordlist size: " + web.getWordlist().size()+"\n");
			CrackingAttempt crack = new CrackingAttempt(pass.length(), web.getWordlist(), pass, false);
			System.out.println("Try cracking with symbols? y or n: ");
			String choose = scanner.nextLine();
			if (choose.equals("y")){
				System.out.println("Currently running ...\n");
				System.out.println(crack.generateSym());
				System.out.println("Number of guesses: " + crack.numCombinations);

			}

			else{
				System.out.println("Currently running ...\n");
				System.out.println(crack.generate());
				System.out.println("Number of guesses: " + crack.numCombinations);

			}

		}

		else{
			System.out.println("Enter the SHA-256 hash:\n");
			String newHash = scanner.nextLine();
			System.out.println("Enter the expected length of the plaintext: ");
			String len = scanner.nextLine();
			web.newLink();
			System.out.println("\nWordlist size: " + web.getWordlist().size()+"\n");
			CrackingAttempt crack = new CrackingAttempt(Integer.parseInt(len), web.getWordlist(), newHash, true);
			System.out.println("Try cracking with symbols? y or n: ");
			String choose = scanner.nextLine();
			if (choose.equals("y")){
				System.out.println("Currently running ...\n");
				System.out.println(crack.generateSym());
				System.out.println("Number of guesses: " + crack.numCombinations);

			}

			else{
				System.out.println("Currently running ...\n");
				System.out.println(crack.generate());
				System.out.println("Number of guesses: " + crack.numCombinations);

			}

		}

	}
}