void main(){
  int a = 10;
  double b = 20;
  double c = a + b;

  // printing c=30.0 in a single line
  print("C=$c");

  // printing c , 30.0 in different lines
  print("C=");
  print(c);

  // printing 5 stars continuously
  print("*"*5);

  String str = "c=${a+b}";
  print("c=$c");
  print("c=${a+b}");
  print(str.length);
  print(str[0]);

  String str1 = "name";
  String str2 = "Name";
  print(str1 == str2);

  bool b1 = true;

  List<int> var_name1 = List<int>.filled(6, 7);
  print(var_name1);

  List<int>numbers = List.generate(5, (index) => index);
  print(numbers);

  List<int>numbers1 = List.generate(5, (index) => index*index);
  print(numbers1);

  print(var_name1 + numbers1);

  numbers1.add(3);
  print(numbers1.elementAt(2));

  for(int i = 0; i <=5; i++){
    print('*'*(5-i));
  }
  for(int i = 1; i <= 5; i++){
    print('*'*i);
  }

  // Upper part of the diamond
  for (int i = 0; i <= 26 - 2; i += 2) {
    int stars = (26 - i) ~/ 2;
    print("${"*" * stars}${" " * i}${"*" * stars}");
  }

  // Lower part of the diamond
  for (int i = 26 - 4; i >= 0; i -= 2) { // Start from n-4 to avoid duplicating the center
    int stars = (26 - i) ~/ 2;
    print("${"*" * stars}${" " * i}${"*" * stars}");
  }

  int z = 5; // First term
  int r = 5; // Common ratio
  int numberOfTerms = 15;

  print("First $numberOfTerms elements of the geometric progression:");
  print("z = $z, r = $r");
  print("------------------------------------");

  int currentTerm = z;

  for (int i = 0; i < numberOfTerms; i++) {
    print("Term ${i + 1}: $currentTerm");
    currentTerm *= r; // Calculate the next term
  }
}