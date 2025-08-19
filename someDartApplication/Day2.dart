import 'dart:io';

//void main() {

  //FILE HANDLING
Future<void> main() async {
  //Reading from a FILE
  var someFile = File("inputData.txt");
  if (await someFile.exists()) {
    print("File exists");
  } else {
    print("File does not exist");
  }

  //Reading as a list of Strings
  var some_File = File('inputData.txt');
  if(await some_File.exists()){
    print("File exists\nContents\n" + '='*40);
    var contents = some_File.readAsLinesSync();
    print(contents);
    print("="*40);
  } else {
    print("File does not exist");
  }
  

  //Writing log to a log file
  var someFile2 = File('inputData.txt');
  var logFile = File('log.txt');
  IOSink stream;

  //OPENING FILE TO WRITE THE LOG DATA
  if (logFile.existsSync()){
    stream = logFile.openWrite(mode: FileMode.append);
  }else{
    stream = logFile.openWrite();
    if (await someFile.exists()){
      print ("File exists\nContents\n" + '='*40);
      var contents = someFile2.readAsLinesSync();
      for (String line in contents)
        print(line);
      print("="*40);
      stream.write("[${DateTime.now()}]File accessed\n");
    } else {
      print('File does not exist');
    }
    await stream.flush();
    await stream.close();

    //DIRECTORY LISTING
    var dir = Directory('.');
    try{
      var file_list = dir.list();
      await for (FileSystemEntity entity in file_list){
        print("${entity.path} ${entity.runtimeType}");
      }
    } catch (e){
      print(e.toString());
    }
  }
  /*
  int no_lines = 5;
  for(int i = 0; i < no_lines; i++){
    print( '*'*(no_lines-i) + ' '*2*i + '*'*(no_lines-i));
  }
  for(int i = 2; i <= no_lines; i++){
    print( '*'*i + ' '*2*(no_lines-i) + '*'*i);
  }

  List<int>numbers = List.generate(5, (index) => index);
  print(numbers);

  numbers = [1,2,3,4,5];

  print("Iteration over the list by using collections.foreach\n" + '*' * 30 );
  numbers.forEach((num) => print(num));

  print("Iteration over the list by using for loop\n" + '*' * 30 );
  for(int i = 0; i < numbers.length; i++){
    print(numbers[i]);
  }

  print("Iteration over the list by using for in loop\n" + '*' * 30 );
  for(int num in numbers){
    print(num);
  }

  print("Enter your name:");
  String? name = stdin.readLineSync();
  print("Your name is: $name");

  int numb = 0;
  print("Enter a number:");
  String? number = stdin.readLineSync();
  if (number!.isNotEmpty)
    numb = int.parse(number);
  print("You entered: $numb");

  int no_lines_new = 0;
  print("Enter a number:");
  String? _ = stdin.readLineSync();
  if(number.isNotEmpty){
    no_lines = int.parse(number);
    print("Number entered is $no_lines");
    print('-'*no_lines_new);
    print('#'*no_lines_new);
    print('-'*no_lines_new);
  }

  // Upper part of the diamond
  for (int i = 0; i <= no_lines_new - 2; i += 2) {
    int stars = (no_lines_new - i) ~/ 2;
    print("${"*" * stars}${" " * i}${"*" * stars}");
  }

  // Lower part of the diamond
  for (int i = no_lines_new - 4; i >= 0; i -= 2) { // Start from n-4 to avoid duplicating the center
    int stars = (no_lines_new - i) ~/ 2;
    print("${"*" * stars}${" " * i}${"*" * stars}");
  }*/
}