package hashcracker;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.Scanner;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashSet;


public class WebScraper{
	private HashSet<String> words;
	private String link;
	private static final HashSet<String> exclude = new HashSet<>(Arrays.asList("a", "and", "it", "is", "for", "an", "as",
		"be", "from", "has", "the", "that", "of", "to", "with", "were", "by", "for", "in", "its", "it", "it's"));

	public WebScraper(){
		words = new HashSet<String>();
		link = null;
	}


	/**
	 * Prompts the user to provide a URL and HTML tag, and then using JSoup, we get the text (string) from each instance of the tag, 
	 * remove punctionation, and then pass the string to a scanner to access each word. We then check if the word is in our HashSet of words
	 * to exclude. If not, add to wordlist. 
	 * 
	 * References: 
	 * https://jsoup.org/cookbook/input/load-document-from-url
	 * https://jsoup.org/apidocs/org/jsoup/Jsoup.html#parse(java.lang.String)
	 * https://jsoup.org/cookbook/extracting-data/selector-syntax
	 * https://docs.oracle.com/javase/8/docs/api/java/lang/String.html
	 * https://www.w3schools.com/Java/ref_scanner_next.asp
	 * 
	 */
	public void newLink(){
		Scanner scanner = new Scanner(System.in);
		String htmlTag = "p";

		System.out.println("Enter the URL of the site to scrape: ");
		link = scanner.nextLine();

		System.out.println("Select an HTML tag? (We use the <p> tag by default). Type y or n : ");
		String choose = scanner.nextLine();

		while (!choose.equals("y") && !choose.equals("n")){
			System.out.println("Must pick either y or n!");
			choose = scanner.nextLine();
		}

		if (choose.equals("y")){
			System.out.println("Enter the HTML tag to scrape (ex: p, a, h1, li)");
			htmlTag = scanner.nextLine();
		}




		try{
			Document doc = Jsoup.connect(link).get();

			Elements elements = doc.select(htmlTag);
			for (Element e : elements){
				String text = e.text();
				String clean = text.replaceAll("[.,!?]", ""); // removes punctuation

				// default scanner delimiter is spaces, so calling next gets the next token (next word)
				Scanner stringScan = new Scanner(clean);
				while(stringScan.hasNext()){
					String current = stringScan.next();
					if (!exclude.contains(current)){
						words.add(current);
					}
					
				}
			}

		}

		catch (IOException e){
			System.err.println(e.getMessage());
		}

	}


	/**
	 * @return private veriable wordlist, which is a HashSet
	 */

	public HashSet<String> getWordlist(){
		return words;
	}

	public static void main(String[] args){
		WebScraper test = new WebScraper();
		test.newLink();

	}


}