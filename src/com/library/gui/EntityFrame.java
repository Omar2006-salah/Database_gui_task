package com.library.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Base JFrame for independent entity management windows.
 */
public abstract class EntityFrame extends JFrame
{
    protected EntityFrame(String title, JPanel content)
    {
        super(title);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        add(content, BorderLayout.CENTER);
    }
}
