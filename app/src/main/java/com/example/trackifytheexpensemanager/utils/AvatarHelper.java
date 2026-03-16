package com.example.trackifytheexpensemanager.utils;

import com.example.trackifytheexpensemanager.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * AvatarHelper - Provides predefined avatar resources
 * 
 * Features:
 * - List of default avatar drawable IDs
 * - Easy avatar selection for users
 * 
 * @author Trackify Team
 */
public class AvatarHelper {

    /**
     * Get list of predefined avatar drawable resource IDs
     * @return List of avatar resource IDs
     */
    public static List<Integer> getAvatarList() {
        return new ArrayList<>(Arrays.asList(
            R.drawable.ic_person,
            R.drawable.ic_star,
            R.drawable.ic_arrow_back
            // TODO: Add more avatar drawables (av_1, av_2, etc.) when available
            // R.drawable.av_1,
            // R.drawable.av_2,
            // R.drawable.av_3,
            // R.drawable.av_4,
            // R.drawable.av_5,
            // R.drawable.av_6,
            // R.drawable.av_7,
            // R.drawable.av_8
        ));
    }

    /**
     * Get a specific avatar by index
     * @param index Index in the avatar list
     * @return Resource ID or default if index out of bounds
     */
    public static int getAvatarByIndex(int index) {
        List<Integer> avatars = getAvatarList();
        if (index >= 0 && index < avatars.size()) {
            return avatars.get(index);
        }
        return R.drawable.ic_person; // Default avatar
    }

    /**
     * Get the default avatar
     * @return Default avatar resource ID
     */
    public static int getDefaultAvatar() {
        return R.drawable.ic_person;
    }

    /**
     * Get total number of available avatars
     * @return Count of avatars
     */
    public static int getAvatarCount() {
        return getAvatarList().size();
    }
}
