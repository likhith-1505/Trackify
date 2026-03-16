package com.example.trackifytheexpensemanager.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * ImageUtils - Utility class for handling profile images
 * 
 * Features:
 * - Copy URI to internal storage
 * - Ensure image persistence
 * - Safe file operations
 * 
 * @author Trackify Team
 */
public class ImageUtils {

    private static final String TAG = "ImageUtils";
    private static final String PROFILE_PHOTO_FILENAME = "profile_photo.jpg";

    /**
     * Copy image from URI to internal storage
     * This ensures the image persists even if deleted from gallery
     * 
     * @param context Application context
     * @param sourceUri Source URI of the image (from gallery/camera)
     * @return String URI of the copied file, or null on failure
     */
    public static String copyUriToInternalStorage(Context context, Uri sourceUri) {
        if (sourceUri == null) {
            Log.e(TAG, "Source URI is null");
            return null;
        }

        InputStream inputStream = null;
        OutputStream outputStream = null;

        try {
            // Open input stream from source URI
            inputStream = context.getContentResolver().openInputStream(sourceUri);
            if (inputStream == null) {
                Log.e(TAG, "Could not open input stream from URI: " + sourceUri);
                return null;
            }

            // Create file in internal storage
            File internalFile = new File(context.getFilesDir(), PROFILE_PHOTO_FILENAME);
            
            // Delete existing file if present
            if (internalFile.exists()) {
                boolean deleted = internalFile.delete();
                Log.d(TAG, "Existing profile photo deleted: " + deleted);
            }

            // Open output stream to internal file
            outputStream = new FileOutputStream(internalFile);

            // Copy data from input to output
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            // Flush and close streams
            outputStream.flush();

            Log.d(TAG, "Image copied to internal storage: " + internalFile.getAbsolutePath());

            // Return URI string of the internal file
            return Uri.fromFile(internalFile).toString();

        } catch (Exception e) {
            Log.e(TAG, "Error copying image to internal storage", e);
            return null;
        } finally {
            // Close streams safely
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error closing streams", e);
            }
        }
    }

    /**
     * Get the internal profile photo file
     * @param context Application context
     * @return File object or null if doesn't exist
     */
    public static File getProfilePhotoFile(Context context) {
        File file = new File(context.getFilesDir(), PROFILE_PHOTO_FILENAME);
        return file.exists() ? file : null;
    }

    /**
     * Delete profile photo from internal storage
     * @param context Application context
     * @return true if deleted successfully
     */
    public static boolean deleteProfilePhoto(Context context) {
        File file = new File(context.getFilesDir(), PROFILE_PHOTO_FILENAME);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    /**
     * Check if profile photo exists in internal storage
     * @param context Application context
     * @return true if file exists
     */
    public static boolean hasProfilePhoto(Context context) {
        File file = new File(context.getFilesDir(), PROFILE_PHOTO_FILENAME);
        return file.exists();
    }
}
