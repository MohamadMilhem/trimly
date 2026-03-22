package com.trimly.data;

import androidx.annotation.Nullable;

/**
 * A generic wrapper class for API and repository responses with status indicators.
 * 
 * This class encapsulates the result of asynchronous operations, providing status
 * information (SUCCESS, ERROR, LOADING) along with optional data and error messages.
 * 
 * Used primarily for wrapping {@link androidx.lifecycle.LiveData} results so UI can
 * react to loading, success, and error states.
 * 
 * @param <T> The type of data being wrapped
 */
public class Resource<T> {
    /**
     * Enum representing the status of a resource operation.
     */
    public enum Status {
        /**
         * Operation completed successfully with data available.
         */
        SUCCESS,
        
        /**
         * Operation failed with an error message.
         */
        ERROR,
        
        /**
         * Operation is in progress, result not yet available.
         */
        LOADING
    }
    
    /**
     * Current status of the resource.
     */
    private final Status status;
    
    /**
     * The data payload (may be null, especially during LOADING or ERROR states).
     */
    @Nullable
    private final T data;
    
    /**
     * Error message (non-null only in ERROR state).
     */
    @Nullable
    private final String message;
    
    /**
     * Private constructor enforcing factory pattern usage.
     * 
     * @param status The status of the resource
     * @param data The optional data payload
     * @param message The optional error message
     */
    private Resource(Status status, @Nullable T data, @Nullable String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }
    
    /**
     * Creates a Resource representing a successful operation with data.
     * 
     * @param data The successful result data
     * @param <T> The type of data
     * @return A Resource with SUCCESS status and the provided data
     */
    public static <T> Resource<T> success(T data) {
        return new Resource<>(Status.SUCCESS, data, null);
    }
    
    /**
     * Creates a Resource representing a failed operation with an error message.
     * 
     * @param message The error message describing the failure
     * @param data Optional partial data that may be available despite the error
     * @param <T> The type of data
     * @return A Resource with ERROR status, the error message, and optional data
     */
    public static <T> Resource<T> error(String message, @Nullable T data) {
        return new Resource<>(Status.ERROR, data, message);
    }
    
    /**
     * Creates a Resource representing an operation in progress.
     * 
     * @param data Optional data (such as cached data from previous operations)
     * @param <T> The type of data
     * @return A Resource with LOADING status and optional data
     */
    public static <T> Resource<T> loading(@Nullable T data) {
        return new Resource<>(Status.LOADING, data, null);
    }
    
    /**
     * Returns the status of this resource.
     * 
     * @return The current {@link Status}
     */
    public Status getStatus() {
        return status;
    }
    
    /**
     * Returns the data payload of this resource.
     * 
     * @return The data, or null if not available
     */
    @Nullable
    public T getData() {
        return data;
    }
    
    /**
     * Returns the error message of this resource.
     * 
     * @return The error message, or null if not in ERROR state
     */
    @Nullable
    public String getMessage() {
        return message;
    }
}
