import 'package:flutter/material.dart';

class FilterDialog extends StatefulWidget {
  final Function(Map<String, dynamic>) onApply;

  const FilterDialog({super.key, required this.onApply});

  @override
  State<FilterDialog> createState() => _FilterDialogState();
}

class _FilterDialogState extends State<FilterDialog> {
  String? _selectedType;
  String? _selectedDateRange = 'this-month';
  final _nameController = TextEditingController();
  final _minAmountController = TextEditingController();
  final _maxAmountController = TextEditingController();

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: const Text('Filter Transactions'),
      content: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            // Transaction name
            TextField(
              controller: _nameController,
              decoration: const InputDecoration(
                labelText: 'Transaction Name',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 8),

            // Transaction type
            DropdownButtonFormField<String>(
              value: _selectedType,
              decoration: const InputDecoration(
                labelText: 'Type',
                border: OutlineInputBorder(),
              ),
              items: const [
                DropdownMenuItem(value: null, child: Text('All')),
                DropdownMenuItem(value: 'INCOME', child: Text('Income')),
                DropdownMenuItem(value: 'EXPENSE', child: Text('Expense')),
              ],
              onChanged: (value) => setState(() => _selectedType = value),
            ),
            const SizedBox(height: 8),

            // Date range
            DropdownButtonFormField<String>(
              value: _selectedDateRange,
              decoration: const InputDecoration(
                labelText: 'Date Range',
                border: OutlineInputBorder(),
              ),
              items: const [
                DropdownMenuItem(value: 'today', child: Text('Today')),
                DropdownMenuItem(value: 'yesterday', child: Text('Yesterday')),
                DropdownMenuItem(value: 'this-week', child: Text('This Week')),
                DropdownMenuItem(value: 'this-month', child: Text('This Month')),
                DropdownMenuItem(value: 'this-year', child: Text('This Year')),
              ],
              onChanged: (value) => setState(() => _selectedDateRange = value),
            ),
            const SizedBox(height: 8),

            // Min amount
            TextField(
              controller: _minAmountController,
              decoration: const InputDecoration(
                labelText: 'Min Amount',
                border: OutlineInputBorder(),
                prefixText: 'TSh ',
              ),
              keyboardType: TextInputType.number,
            ),
            const SizedBox(height: 8),

            // Max amount
            TextField(
              controller: _maxAmountController,
              decoration: const InputDecoration(
                labelText: 'Max Amount',
                border: OutlineInputBorder(),
                prefixText: 'TSh ',
              ),
              keyboardType: TextInputType.number,
            ),
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.pop(context),
          child: const Text('Cancel'),
        ),
        TextButton(
          onPressed: () {
            final filters = {
              'type': _selectedType,
              'name': _nameController.text.trim().isEmpty ? null : _nameController.text.trim(),
              'minAmount': _minAmountController.text.trim().isEmpty
                  ? null
                  : double.tryParse(_minAmountController.text.trim()),
              'maxAmount': _maxAmountController.text.trim().isEmpty
                  ? null
                  : double.tryParse(_maxAmountController.text.trim()),
              'dateRange': _selectedDateRange,
            };
            widget.onApply(filters);
            Navigator.pop(context);
          },
          child: const Text('Apply'),
        ),
      ],
    );
  }
}