import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Flutter Demo',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
      ),
      home: const MyHomePage(title: 'Flutter Demo Home Page'),
    );
  }
}

class MyHomePage extends StatefulWidget {
  const MyHomePage({super.key, required this.title});
  final String title;

  @override
  State<MyHomePage> createState() => _MyHomePageState();
}

class _MyHomePageState extends State<MyHomePage> {
  String? _operation;
  bool _acceptedTerms = false;

  final TextEditingController _num1Controller = TextEditingController();
  final TextEditingController _num2Controller = TextEditingController();
  final TextEditingController _resultController = TextEditingController();

  @override
  void dispose() {
    _num1Controller.dispose();
    _num2Controller.dispose();
    _resultController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
        title: Text(widget.title),
      ),
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16.0),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: <Widget>[
              Image.asset(
                'assets/images/Ganesh.jpg',
                width: 200,
                height: 200,
              ),
              const SizedBox(height: 16),
              TextField(
                controller: _num1Controller,
                decoration: const InputDecoration(
                  labelText: 'Enter number 1',
                  border: OutlineInputBorder(),
                ),
                keyboardType: TextInputType.number,
                inputFormatters: [FilteringTextInputFormatter.digitsOnly],
              ),
              const SizedBox(height: 16),
              TextField(
                controller: _num2Controller,
                decoration: const InputDecoration(
                  labelText: 'Enter number 2',
                  border: OutlineInputBorder(),
                ),
                keyboardType: TextInputType.number,
                inputFormatters: [FilteringTextInputFormatter.digitsOnly],
              ),
              const SizedBox(height: 16),
              Wrap(
                crossAxisAlignment: WrapCrossAlignment.center,
                spacing: 10,
                runSpacing: 8,
                children: [
                  const Text('Select Operation:'),
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Radio<String>(
                        value: 'add',
                        groupValue: _operation,
                        onChanged: (value) {
                          setState(() {
                            _operation = value;
                          });
                        },
                      ),
                      const Text('Add'),
                    ],
                  ),
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Radio<String>(
                        value: 'subtract',
                        groupValue: _operation,
                        onChanged: (value) {
                          setState(() {
                            _operation = value;
                          });
                        },
                      ),
                      const Text('Subtract'),
                    ],
                  ),
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Radio<String>(
                        value: 'multiply',
                        groupValue: _operation,
                        onChanged: (value) {
                          setState(() {
                            _operation = value;
                          });
                        },
                      ),
                      const Text('Multiply'),
                    ],
                  ),
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Radio<String>(
                        value: 'divide',
                        groupValue: _operation,
                        onChanged: (value) {
                          setState(() {
                            _operation = value;
                          });
                        },
                      ),
                      const Text('Divide'),
                    ],
                  ),
                ],
              ),
              const SizedBox(height: 16),
              CheckboxListTile(
                value: _acceptedTerms,
                onChanged: (value) {
                  setState(() {
                    _acceptedTerms = value!;
                  });
                },
                controlAffinity: ListTileControlAffinity.leading,
                title: const Text("I accept the terms and conditions"),
              ),
              const SizedBox(height: 16),

              // Compute + Result Side by Side
              Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  ElevatedButton(
                    onPressed: _acceptedTerms
                        ? () {
                      final num1 = int.tryParse(
                          _num1Controller.text.trim()) ??
                          0;
                      final num2 = int.tryParse(
                          _num2Controller.text.trim()) ??
                          0;
                      String result = '';

                      switch (_operation) {
                        case 'add':
                          result = '${num1 + num2}';
                          break;
                        case 'subtract':
                          result = '${num1 - num2}';
                          break;
                        case 'multiply':
                          result = '${num1 * num2}';
                          break;
                        case 'divide':
                          result = num2 != 0
                              ? '${num1 / num2}'
                              : 'Cannot divide by zero';
                          break;
                        default:
                          result = 'Select an operation';
                      }

                      setState(() {
                        _resultController.text = result;
                      });
                    }
                        : null,
                    child: const Text('Compute'),
                  ),
                  const SizedBox(width: 16),
                  SizedBox(
                    width: 150,
                    child: TextField(
                      controller: _resultController,
                      readOnly: true,
                      decoration: const InputDecoration(
                        labelText: 'Result',
                        border: OutlineInputBorder(),
                      ),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

