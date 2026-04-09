package org.university.util;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PaginationUtil {
    
    public static final int DEFAULT_PAGE_SIZE = 10;
    
    public static JPanel createPaginationPanel(int currentPage, int totalPages, PageChangeListener listener) {
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        
        // Previous button
        JButton prevButton = new JButton("Previous");
        prevButton.setEnabled(currentPage > 1);
        prevButton.addActionListener(e -> {
            if (currentPage > 1) {
                listener.onPageChanged(currentPage - 1);
            }
        });
        
        // Page label
        JLabel pageLabel = new JLabel("Page " + currentPage + " of " + (totalPages > 0 ? totalPages : 1));
        
        // Next button
        JButton nextButton = new JButton("Next");
        nextButton.setEnabled(currentPage < totalPages);
        nextButton.addActionListener(e -> {
            if (currentPage < totalPages) {
                listener.onPageChanged(currentPage + 1);
            }
        });
        
        paginationPanel.add(prevButton);
        paginationPanel.add(pageLabel);
        paginationPanel.add(nextButton);
        
        return paginationPanel;
    }
    
    public static <T> List<T> getPage(List<T> list, int page, int pageSize) {
        if (list == null || list.isEmpty()) {
            return list;
        }
        
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, list.size());
        
        
        if (fromIndex >= list.size()) {
            return new ArrayList<>(); // Return empty list if page is beyond
        }
        
        return list.subList(fromIndex, toIndex);
    }
    
    public static int getTotalPages(int totalItems, int pageSize) {
        return (int) Math.ceil((double) totalItems / pageSize);
    }
    
    @FunctionalInterface
    public interface PageChangeListener {
        void onPageChanged(int newPage);
    }
}
