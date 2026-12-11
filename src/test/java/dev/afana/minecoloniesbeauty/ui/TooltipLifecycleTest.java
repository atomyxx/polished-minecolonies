package dev.afana.minecoloniesbeauty.ui;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class TooltipLifecycleTest {
    static class Node {Node parent;boolean visible=true;List<Node> children=new ArrayList<>();Node(Node p){parent=p;if(p!=null)p.children.add(this);}}
    boolean attached(Node source,Node root){return AttachedPath.visible(source,root,n->n.parent,n->n.visible,(p,c)->p.children.contains(c));}
    @Test void itemRemainsAttachedWhileItsRowIsPresent(){var root=new Node(null);var row=new Node(root);var icon=new Node(row);assertTrue(attached(icon,root));}
    @Test void removalStopsTooltipEvenWhenCursorStateWasNotReset(){var root=new Node(null);var row=new Node(root);var icon=new Node(row);root.children.remove(row);row.parent=null;assertFalse(attached(icon,root));}
    @Test void emptyListClearAlsoStopsTooltipWithStaleParentPointers(){var root=new Node(null);var row=new Node(root);var icon=new Node(row);root.children.clear();assertFalse(attached(icon,root));}
    @Test void hiddenRowsCannotKeepTooltipsVisible(){var root=new Node(null);var row=new Node(root);row.visible=false;assertFalse(attached(new Node(row),root));}
}
