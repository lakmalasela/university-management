package org.university.controller;

import java.util.ArrayList;
import java.util.List;

public interface BaseController<T> {
    
    /**
     * Add a view listener to observe model changes
     */
    void addViewListener(ViewListener<T> listener);
    
    /**
     * Remove a view listener
     */
    void removeViewListener(ViewListener<T> listener);
    
    /**
     * Notify all listeners of data changes
     */
    void notifyViews();
    
    /**
     * Interface for view listeners
     */
    interface ViewListener<T> {
        void onDataChanged(List<T> data);
        void onError(String message);
        void onSuccess(String message);
    }
}
