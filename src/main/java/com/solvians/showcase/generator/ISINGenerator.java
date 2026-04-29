package com.solvians.showcase.generator;

import java.util.concurrent.ThreadLocalRandom;

public class ISINGenerator {


    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public String generateISIN() {

        Integer lettersLength= LETTERS.length();
        Integer alphanumericsLength = ALPHANUMERIC.length();

        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder stringBuilder = new StringBuilder();

        // country code
        for(int i=0;i<2;i++){
            stringBuilder.append(LETTERS.charAt(random.nextInt(lettersLength)));
        }

        //random number
        for(int i=0;i<9;i++){
            stringBuilder.append(ALPHANUMERIC.charAt(random.nextInt(alphanumericsLength)));
        }

        //check digit
        String checkDigit = getCheckDigit(stringBuilder.toString());
        stringBuilder.append(checkDigit);
        return stringBuilder.toString();

    }


    private String getCheckDigit(String isinStr) {

        // convert any letters to numbers
        String lettersToNumbers = getLettersToNumbers(isinStr);
        // every other digit is multiplied by two from right
        StringBuilder numbersAfterMultiplication = new StringBuilder();

        boolean isLengthEven = (lettersToNumbers.length()-1)%2==0;

        for(int i = lettersToNumbers.length()-1;i>=0;i--){
            int digit = Character.getNumericValue(lettersToNumbers.charAt(i));

            if(isLengthEven){
                if(i%2==0){
                    digit = digit*2;
                }
            }else{
                if(i%2==1){
                    digit = digit*2;
                }
            }

            numbersAfterMultiplication.append(digit);
        }

        // add up the resulting string of digits
        int sum = 0;
        for(char c : numbersAfterMultiplication.toString().toCharArray()){
            sum += Character.getNumericValue(c);
        }

        // subtract the sum from the smallest multiple of 10 which is greater than or equal to it
        int multipleOf10 = ((sum + 9) / 10) * 10;
        int checkDigit = multipleOf10 - sum;

        return String.valueOf(checkDigit);
    }

    private String getLettersToNumbers(String letters) {

        StringBuilder lettersToNumbers = new StringBuilder();
        for(char c: letters.toCharArray()){
            if(Character.isLetter(c)){
                int number = c - 'A'+10; // convert letters to numbers
                lettersToNumbers.append(number);
            }else{
                lettersToNumbers.append(c);
            }
        }

        return lettersToNumbers.toString();
    }

    public boolean isValid(String isin) {
        // Check if ISIN is null or not 12 characters long
        if (isin == null || isin.length() != 12) {
            return false;
        }

        String isinWithoutCheckDigit = isin.substring(0, 11);
        String expectedCheckDigit = getCheckDigit(isinWithoutCheckDigit);
        String actualCheckDigit = String.valueOf(isin.charAt(11));
        return expectedCheckDigit.equals(actualCheckDigit);
    }

}
