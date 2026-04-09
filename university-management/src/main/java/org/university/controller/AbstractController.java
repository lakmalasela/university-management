package org.university.controller;

import java.util.ArrayList;
import java.util.List;


public abstract class AbstractController<T> implements BaseController<T> {
    
    protected final List<ViewListener<T>> listeners = new ArrayList<>();
    
    @Override
    public void addViewListener(ViewListener<T> listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    @Override
    public void removeViewListener(ViewListener<T> listener) {
        listeners.remove(listener);
    }
    
    @Override
    public void notifyViews() {
        List<T> data = getAllData();
        for (ViewListener<T> listener : listeners) {
            listener.onDataChanged(data);
        }
    }
    

     // Notify all views of an error

    protected void notifyError(String message) {
        for (ViewListener<T> listener : listeners) {
            listener.onError(message);
        }
    }
    

     // Notify all views of success

    protected void notifySuccess(String message) {
        for (ViewListener<T> listener : listeners) {
            listener.onSuccess(message);
        }
    }
    

    // Get all data - to be implemented by concrete controllers

    protected abstract List<T> getAllData();
}
