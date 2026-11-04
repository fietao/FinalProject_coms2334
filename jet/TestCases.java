import java.util.ArrayList;

public class TestCases {
	public static void main(String[] args) {
		final int TEST_CASES = 100;
		
		MyArrayList<String> ourArrayList = new MyArrayList<String>();
		ArrayList<String> javaArrayList = new ArrayList<String>();
		
		// String Case
		for (int i = 0; i < TEST_CASES; i++) {
			String createdString = "";
			
			for (int l = 0; l < 5; l++) {
				createdString += (char)((Math.random() * 26) + 65);
			}
			
			ourArrayList.add(createdString);
			javaArrayList.add(createdString);
		}
		
		// Traversal
		long ourStartTime = System.nanoTime();
		for (int i = 0; i < TEST_CASES; i++) {
			ourArrayList.get(i);
		}
		long ourEndTime = System.nanoTime();
		System.out.println("Our time elapsed: " + (ourStartTime - ourEndTime));
		
		long javaStartTime = System.nanoTime();
		for (int i = 0; i < TEST_CASES; i++) {
			javaArrayList.get(i);
		}
		long javaEndTime = System.nanoTime();
		System.out.println("Java time elapsed: " + (javaStartTime - javaEndTime));

		
		System.nanoTime();
	}
}
