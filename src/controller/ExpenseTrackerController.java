package controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import model.CSVExporter;
import model.CSVImporter;
import model.ExpenseTrackerModel;
import model.InputValidation;
import model.Transaction;
import view.ExpenseTrackerView;
import org.tinylog.Logger;

/**
 * Provides the application programming layer to support the
 * following interface: addTransaction, delete, import, export.
 * 
 * NOTE) Represents the Controller in the MVC architecture pattern.
 */
public class ExpenseTrackerController {
	private ExpenseTrackerModel model = new ExpenseTrackerModel();    
    private ExpenseTrackerView view = new ExpenseTrackerView(model);
    
    public ExpenseTrackerController() {
    	super();
    	
    	// Hook up the view and controller
    	
        // Handle add transaction button clicks
        view.getDataPanelView().getAddTransactionBtn().addActionListener(e -> {
        	addTransaction();
        });
        
        // Handle "Delete" menu item clicks
        view.getDeleteMenuItem().addActionListener(e -> {
        	delete();
        });
        
        // Handle "Open File..." menu item clicks
        view.getOpenFileMenuItem().addActionListener(e -> {
        	openFile();
        });
        
        // Handle "Save" menu item clicks
        view.getSaveAsMenuItem().addActionListener(e -> {	  
        	saveAs();
        });
        
        // Handle "Analyze" button clicks
        view.getAnalysisPanelView().getAnalyzeButton().addActionListener(e -> {
        	performDataAnalysis();
        });
        
        // Initialize view
        view.setVisible(true);
    }
    
    public ExpenseTrackerModel getModel() {
    	// For testing purposes
    	return this.model;
    }
    
    public ExpenseTrackerView getView() {
    	// For testing purposes
    	return this.view;
    }
    
    public void addTransaction() { 
    	try {
    		// Get transaction data from view
    		double amount = view.getDataPanelView().getAmount(); 
    		String category = view.getDataPanelView().getCategory();

			Logger.info("Attempting to add transaction: amount={}, category={}", amount, category);

    		// Create transaction object
    		Transaction t = new Transaction(amount, category);

    		// Call controller to add transaction
    		model.addTransaction(t);
    		view.refresh();
    	}
    	catch (NumberFormatException nfe) {
			Logger.error(nfe, "Failed to add transaction because amount could not be parsed.");
    		view.displayErrorMessage("The amount cannot be parsed as a double number.");
    	}
    	catch (IllegalArgumentException iae) {
			Logger.warn(iae, "Failed to add transaction because input was invalid.");
    		view.displayErrorMessage(iae.getMessage());
    	}
    }
    
    public void delete() {
        int selectedTransactionID = view.getDataPanelView().getSelectedTransactionID();
		Logger.info("Attempting to delete transaction at selected row={}", selectedTransactionID);

    	boolean removed = model.removeTransaction(selectedTransactionID);
    	if (! removed) {
			Logger.warn("Delete failed because no valid transaction was selected. Selected row={}", selectedTransactionID);
    		view.displayErrorMessage("A valid transaction was not selected to be removed.");
    	}
    	else {
			Logger.info("Transaction deleted successfully. Transaction count={}", model.getTransactions().size());
    		view.refresh();
    	}
    }
    
    public void openFile() {
    	String inputFileName = view.showFileChooser(true);
    	if (inputFileName != null) {  	    
			Logger.info("Opening transaction file: {}", inputFileName);

    		int transactionCount = model.getTransactions().size();
    		for (int i = 0; i < transactionCount; i++) {
    			model.removeTransaction(0);
    		}

    		try {
    			CSVImporter csvImporter = new CSVImporter();
    			List<Transaction> importedTransactionsList = csvImporter.importTransactions(inputFileName);
    			for (Transaction importedTransaction : importedTransactionsList) {				
    				model.addTransaction(importedTransaction);
    			}
				Logger.info("Imported {} transactions from file.", importedTransactionsList.size());
    		}
    		catch (IOException ioe) {
				Logger.error(ioe, "Failed to import transactions from file: {}", inputFileName);
    			view.displayErrorMessage(ioe.getMessage());
    		}
    		view.refresh();
    	}
		else {
			Logger.info("Open file operation cancelled.");
		}

    }
    
    public void saveAs() {
    	String outputFileName = view.showFileChooser(false);
    	if (outputFileName != null) {
			Logger.info("Saving {} transactions to file: {}", model.getTransactions().size(), outputFileName);

    		CSVExporter csvExporter = new CSVExporter();
    		String errorMessage = csvExporter.exportTransactions(model.getTransactions(), outputFileName);
    		if (errorMessage != null) {
				Logger.error("Failed to save transactions: {}", errorMessage);
    			view.displayErrorMessage(errorMessage);
    		}
			else {
				Logger.info("Transactions saved successfully.");
			}
    	}
		else {
			Logger.info("Save operation cancelled.");
		}
    }
    
    public void performDataAnalysis() {
		Logger.info("Performing data analysis. Transaction count={}", model.getTransactions().size());
    	view.getAnalysisPanelView().performDataAnalysis(model);
		Logger.info("Data analysis completed.");
    }
}
