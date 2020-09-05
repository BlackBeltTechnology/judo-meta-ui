package hu.blackbelt.judo.meta.ui.runtime;

import hu.blackbelt.judo.meta.ui.Axis;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Tab;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.VisualElement;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;

import java.util.ListIterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

public class UiUtils {

    /**
     * Check whether a visual element is a Flex object with vertical direction
     *
     * @param element visual element
     * @return true if the element is a Flex object with vertical direction, false otherwise
     */
    public static boolean isVerticalFlex(VisualElement element) {
    	return (element instanceof Flex) && ((Flex) element).getDirection().equals(Axis.VERTICAL);
    }
    
    /**
     * Check whether a visual element is a Flex object with horizontal direction
     *
     * @param element visual element
     * @return true if the element is a Flex object with horizontal direction, false otherwise
     */
    public static boolean isHorizontalFlex(VisualElement element) {
    	return (element instanceof Flex) && ((Flex) element).getDirection().equals(Axis.HORIZONTAL);
    }
    
    /**
     * Get the sum of the row values of a Container's children
     *
     * @param element a Container object
     * @return the sum of the row values of element's children
     */
    public static int getSumOfRows(Container element) {
    	int sum = element.getChildren().stream().map(c -> c.getRow()).mapToInt(Integer::valueOf).sum();
    	return sum > 0 ? sum : element.getRow();
    }
    
    /**
     * Get the maximum of the row values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the row values of element's children
     */
    public static int getMaxOfRows(Container element) {
    	return element.getChildren().stream().map(c -> c.getRow()).mapToInt(Integer::valueOf).max().orElse(element.getRow());
    }

    /**
     * Get the sum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the sum of the col values of element's children
     */
    public static int getSumOfCols(Container element) {
    	int sum = element.getChildren().stream().map(c -> c.getCol()).mapToInt(Integer::valueOf).sum();
    	return sum > 0 ? sum : element.getCol();
    }
    
    /**
     * Get the maximum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the col values of element's children
     */
    public static int getMaxOfCols(Container element) {
    	return element.getChildren().stream().map(c -> c.getCol()).mapToInt(Integer::valueOf).max().orElse(element.getCol());
    }
    
    /**
     * Resets the col value of an element if the given value is less than the current col value.
     *
     * @param element a VisualElement object
     * @param width the desired col value of the element (if the actual col value is greater, the desired value will be set)
     */
    private static void shrinkColSize(VisualElement element, int width) {
    	if (element.getCol() > width) {
    		element.setCol(width);
    	}
    }
    
    /**
     * Resets the row value of an element if the current row value is less than the given value.
     *
     * @param element a VisualElement object
     * @param height the desired row value of the element (if the actual row value is less, the desired value will be set)
     */
    private static void extendRowSize(VisualElement element, int height) {
    	if (element.getRow() < height) {
    		element.setRow(height);
    	}
    }

    /**
     * Decides whether the given visual element should be reorganized horizontally, meaning that its contained elements do not fit inside the element.
     *
     * @param element a VisualElement object
     * @return true if the element is a Flex object with horizontal direction and the sum of the col values of its children is greater than its own col value, false otherwise
     */
    private static boolean mustOrganizeHorizontally(VisualElement element) {
    	if (isHorizontalFlex(element)) {
    		int sum = getSumOfCols((Container) element);
    		int width = element.getCol();
    		return sum > width;
    	} else {
    		return false;
    	}
    }
    
    /**
     * Recursively regroups child elements of a container Visual Element, if they don't fit horizontally within the container element,
     * at the same time recalculates row value of the containers, if the children don't fit vertically.
     * Tab Elements of a TabController are first resized horizontally to match the TabController size. Tab elements are than reorganized recursively, then the row values are set to the biggest row value of all elements.
     *
     * @param element a VisualElement object
     * @param the requested column
     */
    public static void organizeElements(VisualElement element, int width) {
    	if ((element instanceof Container)) {
    		
    		element.setCol(width);
    		ListIterator<VisualElement> childIterator = ((Container) element).getChildren().listIterator();
    		
    		if (mustOrganizeHorizontally(element)) {
    			Flex inner = newFlexBuilder()
    					.withName(element.getName() + "Inner")
    					.withDirection(Axis.VERTICAL)
    					.withCol(element.getCol())
    					.withRow(1)
    					.build();
    			int groupCounter = 1;
    			Flex group = newFlexBuilder()
    					.withName(inner.getName() + "Group" + (groupCounter++))
    					.withDirection(Axis.HORIZONTAL)
    					.withCol(element.getCol())
    					.withRow(1)
    					.build();
    			inner.getChildren().add(group);
    			int columnCounter = 0;
        		
        		while (childIterator.hasNext()) {
        	    	VisualElement child = childIterator.next();
        	    	shrinkColSize(child, width);
        	       	
        	   		if (width < columnCounter + child.getCol()) {
        	   			group = newFlexBuilder().withName(inner.getName() + "Group" + (groupCounter++)).withDirection(Axis.HORIZONTAL).withCol(width).withRow(1).build();
        	   			inner.getChildren().add(group);
        	   			inner.setRow(inner.getRow() + group.getRow());
        	   			columnCounter = 0;
        	   		}
        	    		
        	   		childIterator.remove();
        	   		group.getChildren().add(child);
        	   		columnCounter += child.getCol();
        	   		
        	   		organizeElements(child, child.getCol());
        	   		
        	   		if (group.getRow() < child.getRow()) {
        	   			inner.setRow(inner.getRow() - group.getRow());
        	   			group.setRow(child.getRow());
        	   			inner.setRow(inner.getRow() + group.getRow());
        	   		}
        		}
        	    ((Container) element).getChildren().add(inner);
        	    extendRowSize(element, inner.getRow());
        	    
    		} else {
    			
    			boolean horizontal = isHorizontalFlex(element);
    			int height = 0;
    			
    			while(childIterator.hasNext()) {
    				
    				VisualElement child = childIterator.next();
    		    	shrinkColSize(child, width);
    		    	
    		    	organizeElements(child, child.getCol());
    		    	
    		    	if (horizontal) {
    		    		if (height < child.getRow()) {
    		    			height = child.getRow();
    		    		}
    		    	} else {
    		    		height += child.getRow();
    		    	}
    			}
    			extendRowSize(element, height);
    		}
        } else if (element instanceof TabController) {
        	((TabController) element).getTabs().stream().forEach(t -> {
        		t.getElement().setCol(element.getCol());
        		
        		organizeElements(t.getElement(), t.getElement().getCol());
        		
        		if (element.getRow() < t.getElement().getRow()) {
        			element.setRow(t.getElement().getRow());
        		}
        	});

        	int rowSize = element.getRow();
        	
        	((TabController) element).getTabs().stream().forEach(t -> {
        		t.getElement().setRow(rowSize);
        	});

        	element.setRow(rowSize + ((TabController) element).getControllerRow());
        }
    }
    
    /**
     * Get all contents with a type from resource set of a given EObject.
     *
     * @param eObject EObject in the resource set
     * @param clazz   type class for filtering
     * @param <T>     type for filtering
     * @return stream of contents
     */
    public static <T> Stream<T> getAllContents(final EObject eObject, final Class<T> clazz) {
        if (eObject.eResource() == null) {
            throw new IllegalStateException("No object added to resource - " + eObject.eClass().toString());
        }
        final ResourceSet resourceSet = eObject.eResource().getResourceSet();
        if (resourceSet == null) {
            throw new IllegalStateException("No resource in resourceset");
        }
        final Iterable<Notifier> uiContents = resourceSet::getAllContents;
        return StreamSupport.stream(uiContents.spliterator(), true).filter(e -> clazz.isAssignableFrom(e.getClass()))
                .map(e -> (T) e);
    }
}
