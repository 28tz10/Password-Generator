package hashcracker;

import java.util.*;
import java.io.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordRanker{

	public static String getStringFromUser() {
        Scanner scanner = new Scanner(System.in);
        while (!scanner.hasNextLine()) { scanner.nextLine(); }
        return scanner.nextLine();
    }

    public static int getIntFromUser() {
        Scanner scanner = new Scanner(System.in);
        while (!scanner.hasNextInt()) { scanner.nextLine(); }
        return scanner.nextInt();
    }

    /**
	 * Returns a score based on the contents (letters, numbers, symbols) of the given password
	 */
    public static int measure(String string){
    	int score = 0;
    	String prevChar = "";
    	String prevInt = "";
    	for (char c : string.toCharArray()){
    		if (Character.isLetter(c) && Character.isLowerCase(c)){
    			score = score + 1;
    		}else if (Character.isDigit(c)){
    			if (prevChar.equals(c)){
    				score = score + 2;
    			}else{
    				score = score + 3;
    			}
    			prevInt = String.valueOf(c);
    		}else if (Character.isLetter(c) && Character.isUpperCase(c)){
    			score = score + 4;
    		}else{
    			if (prevChar.equals(c)){
    				score = score + 6;
    			}else{
    				score = score + 5;
    			}
    			prevChar = String.valueOf(c);
    		}
    	}
    	return score;
    }

	public static void main(String[] args){

		HashMap<String, Integer> passwords = new HashMap<String, Integer>();

		System.out.println("Hi there! Welcome to:");
		System.out.println("☆ ☆ ☆ Find the Best Password ☆ ☆ ☆");
		System.out.println("This program will allow you to generate the most optimal password given your desired password length and keyword.");
		System.out.println("To start, enter the desired length of your password (suggested length is less than 9 characters):");
		int lengthOfPass = getIntFromUser();

		System.out.println("WARNING: Your word can not be longer than the length of the password! Proceed with caution.");
		System.out.println("Now, enter the special word you would like in your password:");
		String keyword = getStringFromUser();

		PasswordBuilder pb = new PasswordBuilder(lengthOfPass, keyword);
		pb.generatePassBase();
		pb.updatePass();
		System.out.println("---Generated " + pb.updatedPasswords.size() + " passwords---");

        for (String password : pb.updatedPasswords) {
            int strength = measure(password);
            passwords.put(password, strength);
        }
        int highestScore = Collections.max(passwords.values());

        ArrayList<String> bestPasswords = new ArrayList<>();
        for (Map.Entry<String, Integer> password : passwords.entrySet()){
        	if (password.getValue() == highestScore){
        		bestPasswords.add(password.getKey());
        	}
        }
		System.out.println("How ☆ ☆ ☆ Best ☆ ☆ ☆ passwords would you like to generate?");
        int numOfPasswords = getIntFromUser();
        
        for (int i=0; i<numOfPasswords; i++){
        	System.out.println(bestPasswords.get(i));
        }
	}
}