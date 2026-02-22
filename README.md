
# Final Project: Dictionary-based Hash Cracker
Authors:
- [Xin Qiu](https://github.com/xqiuy)
- [Tiffany Zheng](https://github.com/28tz10)

## Overview
We created a hashcracker that performs a dictionary attack on a provided or created SHA-256 hash (with UTF-8 input encoding). Our program includes a built-in webscraper, which allows the user to generate practical wordlists from websites by storing words from HTML elements in a hashset. Currently, our hashcracker handles numbers and symbols (depending on the user's preference) in combination with one term from the wordlist.

Our tool is intended to demonstrate the dangers of short passwords and, in particular, passwords that lack randomness. For instance, if it is known that a person is a big fan of Pokémon and often uses it in their social media handles, it would be fair to assume that their password may also include Pokémon. In that case, our tool can be used to scrape the Pokémon wiki and generate password combinations that feature a string with Pokémon and a combination of digits and special characters.

Another particularly effective (and threatening) application of our tool that could be easily implemented in a future update is using passwords recovered from breaches and common passwords (like rockyou.txt) and morphing them by adding numbers.

One issue our program faces is the time it takes to run, which is a good thing in the context of security. That is not to say that certain hashes are impossible to crack, as with persistence and a strong wordlist, we will eventually generate a result (even if it takes multiple hours).

As a takeaway, adding randomness and more characters to your password will easily increase its complexity and make it unreasonable to attempt cracking using brute force or even dictionary approaches. Instead of using a term (or even variations like h3ll0, which can also be guessed) to create easily memorizable passwords, use a password generator service to generate and store your passwords.
## Run Locally
Our file structure is somewhat unnecessarily cluttered, due to our use of Apache Maven for project management and following the recommended file structure for that. With that, follow these instructions to run the program.

First and foremost, download our program.

Before you run this program, make sure you are in the same directory as the target folder in the terminal. This is where the uber jar file is generated and stored. You can use this on the command line (Note: adjust depending on the location of the downloaded program)
```
cd cs136/final-project/hashcracker/target
```
To check, run `pwd` on the Terminal. You should see something like (although not the same as)

```
/Users/tiffanyzheng/cs136/final-project/hashcracker/target
``` 
Then, run the following command to run the uber jar file.

```
java -jar hashcracker-1.0-SNAPSHOT.jar
```

Then, the program should run and provide further instructions.

## Example Sites To Scrape
- https://pokemondb.net/pokedex/national
We recommend picking a pokemon with a short name, like Mew. Otherwise the program takes a while to run. The pokemon are stored in <a> elements.


## Web Scraping Process
Our program uses the Jsoup library to connect to a given URL and then get and parse its HTML file. We obtain the text from selected HTML tags from the file, then use a scanner to access each word from the text and add them to our HashSet wordlist.
## Cracking Process
Given a specified length, as we iterate through our wordlist, we subtract the length of the word from the total length of the password. The remaining number represents the number of characters that are numerical digits (or symbols, hoping to add this feature). Let the value of the remaining characters be n. For each word, there will be 10^n combinations of number value and placements within the password length constraint. 
## Circular Buffer Implementation
A circular buffer is a linear collection of items, similar to that of an array, except that it has a head pointer and a tail pointer that allow us to use an array as a continuous ring of elements. A circular buffer follows a FIFO (first-in-first-out) policy, since it overwrites the oldest element in the buffer. We chose to use a circular buffer as our data structure because we wanted to be able to generate passwords relatively quickly, given that brute-force password guessing already has a very high time complexity. By implementing our circular buffer with an array, we were able to have constant time complexity for both inserting items into our circular buffer and rotating the entire buffer, which is very effective for fast password creation in our program. In addition, since we are overwriting previous values in the circular buffer, we can recycle space in memory (which is helpful since we have relatively large datasets, both in our dictionaries and storage of passwords).

## Compiling and Executing Individual Files
(Note: The WebScraper.java file in the hashcracker will not be able to compile/run without Maven.)
Before you compile and run this program, make sure you are in the same directory as the hashcracker folder in the terminal. You can use this on the command line (Note: adjust depending on the location of the downloaded program)
```
cd cs136/final-project/hashcracker/src/main/java/hashcracker
```

To check, run `pwd` on the Terminal. You should see something like (although not the same as)

```
/Users/tiffanyzheng/cs136/final-project/hashcracker/src/main/java/hashcracker/
``` 

First, make a bin directory where Java will store and read the .class files.

```
mkdir bin
```

Then run the following command to compile your programs 

```
javac -d bin CircularBuffer.java PasswordBuilder.java PasswordRanker.java CircularBufferADT.java
```

Run the following command to execute: 

```
java -cp bin hashcracker/CircularBuffer

java -cp bin hashcracker/PasswordBuilder

java -cp bin hashcracker/PasswordRanker
```

