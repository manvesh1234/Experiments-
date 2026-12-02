package com.hms.ui;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;

/** A page with a title, action buttons, search box and a data table inside a card. */
abstract class TablePage extends Page {
    protected final Widgets.Table table;
    protected final Widgets.Field search = Widgets.field(20).hint("Search…");
    protected final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    protected final JPanel filters = Widgets.clear(new FlowLayout(FlowLayout.LEFT, 10, 0));
    private final JLabel count = Widgets.label(" ", Font.PLAIN, 12.5f, Theme.MUTED);

    TablePage(String title, String subtitle, String... cols) {
        table = new Widgets.Table(cols);
        actions.setOpaque(false);
        add(header(title, subtitle, actions), BorderLayout.NORTH);

        Widgets.Card card = new Widgets.Card(new BorderLayout(0, 14));
        JPanel bar = Widgets.clear(new BorderLayout(12, 0));
        JPanel left = Widgets.clear(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.add(search);
        left.add(filters);
        bar.add(left, BorderLayout.WEST);
        bar.add(count, BorderLayout.EAST);
        card.add(bar, BorderLayout.NORTH);

        JScrollPane sp = Widgets.scroll(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(sp, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) onOpen(table.selectedId());
            }
        });
    }

    protected abstract List<Object[]> rows();
    protected void onOpen(String id) {}

    private void applyFilter() {
        @SuppressWarnings("unchecked")
        TableRowSorter<javax.swing.table.TableModel> s = (TableRowSorter<javax.swing.table.TableModel>) table.getRowSorter();
        String q = search.getText().trim();
        s.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
        count.setText(table.getRowCount() + " of " + table.m().getRowCount() + " records");
    }

    @Override void refresh() {
        table.clearSelection();
        table.m().setRowCount(0);
        for (Object[] r : rows()) table.m().addRow(r);
        if (table.getColumnCount() > 0) table.getColumnModel().getColumn(0).setMaxWidth(96);
        table.fitColumns();
        applyFilter();
    }

    /** Returns the selected id or shows a hint toast. */
    protected String needSelection(String what) {
        String id = table.selectedId();
        if (id == null) Toast.warn(this, "Select " + what + " first");
        return id;
    }
}
