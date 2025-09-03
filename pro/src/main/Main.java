package main;

import javax.swing.SwingUtilities;


import testr.first;


public class Main {

	public static void main(String[] args) {
		
	       SwingUtilities.invokeLater(() -> {
	    	   first app = new first();
	            app.setVisible(true);

	       });

}
}