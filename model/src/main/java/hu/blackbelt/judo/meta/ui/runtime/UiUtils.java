package hu.blackbelt.judo.meta.ui.runtime;

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Axis;
import hu.blackbelt.judo.meta.ui.Stretch;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.CrossAxisAlignment;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.LayoutType;
import hu.blackbelt.judo.meta.ui.MainAxisAlignment;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.Spacer;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.VisualElement;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;

import java.util.HashMap;
import java.util.ListIterator;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UiUtils {

	private static final Logger log = LoggerFactory.getLogger(UiUtils.class);
	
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
    public static double getSumOfRows(Container element) {
    	double sum = element.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
    	return sum > 0 ? sum : element.getRow();
    }
    
    /**
     * Get the maximum of the row values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the row values of element's children
     */
    public static double getMaxOfRows(Container element) {
    	return element.getChildren().stream().map(c -> c.getRow()).mapToDouble(Double::valueOf).max().orElse(element.getRow());
    }

    /**
     * Get the sum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the sum of the col values of element's children
     */
    public static double getSumOfCols(Container element) {
    	double sum = element.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
    	return sum > 0 ? sum : element.getCol();
    }
    
    /**
     * Get the maximum of the col values of a Container's children
     *
     * @param element a Container object
     * @return the maximum of the col values of element's children
     */
    public static double getMaxOfCols(Container element) {
    	return element.getChildren().stream().map(c -> c.getCol()).mapToDouble(Double::valueOf).max().orElse(element.getCol());
    }
    
    /**
     * Resets the col value of an element if the given value is less than the current col value.
     *
     * @param element a VisualElement object
     * @param width the desired col value of the element (if the actual col value is greater, the desired value will be set)
     */
    private static void shrinkColSize(VisualElement element, double width) {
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
    private static void extendRowSize(VisualElement element, double height) {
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
    		double sum = getSumOfCols((Container) element);
    		double width = element.getCol();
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
     * @param width the requested column
     */
    public static void organizeElements(VisualElement element, double width) {
    	if ((element instanceof Container)) {
    		
    		element.setCol(width);
    		ListIterator<VisualElement> childIterator = ((Container) element).getChildren().listIterator();
    		
    		if (mustOrganizeHorizontally(element)) {
    			Flex inner = newFlexBuilder()
    					.withName(element.getName() + "Inner")
    					.withDirection(Axis.VERTICAL)
    					.withMainAxisAlignment(MainAxisAlignment.START)
    					.withCrossAxisAlignment(CrossAxisAlignment.CENTER)
    					.withStretch(Stretch.BOTH)
    					.withCol(width)
    					.withRow(element.getRow())
    					.build();
    			int groupCounter = 1;
    			Flex group = newFlexBuilder()
    					.withName(inner.getName() + "Group" + (groupCounter++))
    					.withDirection(Axis.HORIZONTAL)
    					.withMainAxisAlignment(((Flex)element).getMainAxisAlignment())
    					.withCrossAxisAlignment(((Flex)element).getCrossAxisAlignment())
    					.withStretch(Stretch.BOTH)
    					.withCol(width)
    					.withRow(element.getRow())
    					.build();
    			inner.getChildren().add(group);
    			double columnCounter = 0;
        		
        		while (childIterator.hasNext()) {
        	    	VisualElement child = childIterator.next();
        	    	shrinkColSize(child, width);
        	       	
        	   		if (width < columnCounter + child.getCol()) {
        	   			group = newFlexBuilder().withName(inner.getName() + "Group" + (groupCounter++))
        	   					.withDirection(Axis.HORIZONTAL)
        	   					.withMainAxisAlignment(((Flex)element).getMainAxisAlignment())
            					.withCrossAxisAlignment(((Flex)element).getCrossAxisAlignment())
            					.withStretch(Stretch.BOTH)
            					.withCol(width)
            					.withRow(element.getRow())
            					.build();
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
        	    
    		} else if (isVerticalFlex(element)) {
    			
    			double rowcounter = 0;
    			
    			while(childIterator.hasNext()) {
    				VisualElement child = childIterator.next();
    		    	shrinkColSize(child, width);
    		    	organizeElements(child, child.getCol());
    		    	rowcounter += child.getRow();
    			}
    			extendRowSize(element, rowcounter);
    			
    		} else if (isHorizontalFlex(element)){
    			
    			double height = 0;
    			
    			while(childIterator.hasNext()) {
    				VisualElement child = childIterator.next();
    		    	shrinkColSize(child, width);
    		    	organizeElements(child, child.getCol());
    		    	if (height < child.getRow()) {
		    			height = child.getRow();
		    		}
    			}
    			extendRowSize(element, height);
    		}
        } else if (element instanceof TabController) {
        	((TabController) element).getTabs().stream().forEach(t -> {
        		t.getElement().setCol(width);
        		
        		organizeElements(t.getElement(), width);
        		
        		if (element.getRow() < t.getElement().getRow()) {
        			element.setRow(t.getElement().getRow());
        		}
        	});

        	double rowSize = element.getRow();
        	
        	((TabController) element).getTabs().stream().forEach(t -> {
        		t.getElement().setRow(rowSize);
        	});

        	element.setRow(rowSize + ((TabController) element).getControllerRow());
        }
    }

    /**
     * Organizes the elements of the given application according to the given col value.
     * Iterates through the page definitions of the application, and organizes its page containers, if they have the given layout type.
     *
     * @param application	the application to be organized
     * @param layoutName	name of the layout type
     * @param layoutCol		col of the layout type
     */
	public static void organizeApplication(Application application, String layoutName, int layoutCol) {
		
		LayoutType layout = application.getLayoutTypes().stream().filter(l -> l.getName().equals(layoutName)).findFirst()
				.orElse(newLayoutTypeBuilder().withName(layoutName).withCols(layoutCol).withOriginal(false).build());
    	
    	if (!application.getLayoutTypes().contains(layout)) {
    		application.getLayoutTypes().add(layout);
    	}
    	
    	application.getPages().stream().forEach(p -> {
    		
    		Optional<PageContainer> existingByName = p.getContainers().stream().filter(c -> c.getLayoutType().equals(layout)).findAny();
    		Optional<PageContainer> cloneable = p.getContainers().stream().filter(c -> c.getLayoutType().isOriginal()).findAny();

    		if (!existingByName.isPresent()) {
				if (cloneable.isPresent()) {
					PageContainer newContainer =  clonePageContainerWithLayoutType(cloneable.get(), layout);
					organizeElements(newContainer, layoutCol);
					setLayout(newContainer);
				} else {
					throw new IllegalStateException("PageDefinition " + p.getFQName() + " must have at least one original page container") ;
				}
			}
    	});
	}

    /**
     * Clones the given PageContainer with the requested LayoutType.
     * The cloned PageContainer is then added to the containers of the PageDefinition.
     *
     * @param containerToClone	the page container that needs to be cloned
     * @param layoutType		the layout type of the copy of the container
     * @return the cloned PageContainer
     */
	public static PageContainer clonePageContainerWithLayoutType(PageContainer containerToClone, LayoutType layoutType) {
		PageDefinition pageDefinition = (PageDefinition) containerToClone.eContainer();
		String name = layoutType.getName();
		
		PageContainer newPageContainer = EcoreUtil.copy(containerToClone);
		usePageContainer(newPageContainer)
			.withName(name)
			.withLayoutType(layoutType)
			.build();
		
		usePageDefinition(pageDefinition)
			.withContainers(newPageContainer)
			.build();

		return newPageContainer;
	}
	
	public static void setLayout(VisualElement group) {
		
		if (isHorizontalFlex(group)) {
			Flex flexGroup = (Flex) group;
			if (group.getCol() - getSumOfCols(((Flex) group)) > 0.01) {
				if (flexGroup.getChildren().stream().allMatch(c -> !c.isHorizontalGrow())) {
					double remain = flexGroup.getCol() - getSumOfCols(flexGroup);
					
					if (flexGroup.getIsMainAxisAlignmentStart() || flexGroup.getIsMainAxisAlignmentEnd() || flexGroup.getIsMainAxisAlignmentCenter()) {
						Spacer spacer = newSpacerBuilder().withName("Spacer" + flexGroup.getName())
								.withRow(flexGroup.getRow()).withCol(remain).build();
						
						if (flexGroup.getIsMainAxisAlignmentStart()) {
							flexGroup.getChildren().add(spacer);
						} else if (flexGroup.getIsMainAxisAlignmentEnd()) {
							flexGroup.getChildren().add(0, spacer);
						} else {
							spacer.setCol(remain / 2);
							flexGroup.getChildren().add(0, spacer);
							Spacer otherSpacer = newSpacerBuilder().withName("Spacer2" + flexGroup.getName())
									.withRow(flexGroup.getRow()).withCol(remain / 2).build();
							flexGroup.getChildren().add(otherSpacer);
						}
						
					} else if (flexGroup.getIsMainAxisAlignmentSpaceBetween() || flexGroup.getIsMainAxisAlignmentSpaceAround()) {
						int spacers = flexGroup.getChildren().size();
						
						for (int i = 1; i < (spacers * 2 - 1); i+=2) {
							Spacer spacer = newSpacerBuilder().withName("Spacer" + String.valueOf(i) + flexGroup.getName())
									.withRow(flexGroup.getRow()).build();
							if (flexGroup.getIsMainAxisAlignmentSpaceBetween()) {
								spacer.setCol(remain / (spacers - 1));
							} else {
								spacer.setCol(remain / spacers);
							}
							flexGroup.getChildren().add(i, spacer);
						}
						
						if (flexGroup.getIsMainAxisAlignmentSpaceAround() || spacers == 1) {
							Spacer spacer1 = newSpacerBuilder().withName("SpacerFirst" + flexGroup.getName())
									.withRow(flexGroup.getRow()).withCol(remain / spacers / 2).build();
							Spacer spacer2 = newSpacerBuilder().withName("SpacerLast" + flexGroup.getName())
									.withRow(flexGroup.getRow()).withCol(remain / spacers / 2).build();
							flexGroup.getChildren().add(0, spacer1);
							flexGroup.getChildren().add(spacer2);
						}
					}
					
					flexGroup.getChildren().stream().forEach(c -> {
						if (c.isVerticalGrow()) {
							c.setRow(group.getRow());
						}
						setLayout(c);
					});
								
				} else if (flexGroup.getChildren().stream().anyMatch(c -> !c.isHorizontalGrow()) || flexGroup.getChildren().stream().anyMatch(c -> c.isHorizontalGrow())) {
						double sumOfColsOfGrow = flexGroup.getChildren().stream()
								.filter(c -> c.isHorizontalGrow())
								.map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
						double remain = flexGroup.getCol() - getSumOfCols(flexGroup);
						
						flexGroup.getChildren().stream().forEach(c -> {
							if (c.isHorizontalGrow()) {
								double newCol = c.getCol() * (1 + remain / sumOfColsOfGrow);
								c.setCol(newCol);
							}
							if (c.isVerticalGrow()) {
								c.setRow(group.getRow());
							}
							setLayout(c);
						});
				} else {
					flexGroup.getChildren().stream().forEach(c -> {
						if (c.isVerticalGrow()) {
							c.setRow(group.getRow());
						}
						setLayout(c);
					});
				}
			} else {
				flexGroup.getChildren().stream().forEach(c -> {
					if (c.isVerticalGrow()) {
						c.setRow(group.getRow());
					}
					setLayout(c);
				});
			}
			
		} else if (isVerticalFlex(group)) {
			Flex flexGroup = (Flex) group;
			double sumOfRowsOfGrow = flexGroup.getChildren().stream()
					.filter(c -> c.isVerticalGrow())
					.map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
			double remain = flexGroup.getRow() - getSumOfRows(flexGroup);
			
			if (flexGroup.getChildren().stream().anyMatch(c -> c.getCol() < flexGroup.getCol())) {
				
				if (flexGroup.getIsCrossAxisAlignmentStart() || flexGroup.getIsCrossAxisAlignmentEnd() || flexGroup.getIsCrossAxisAlignmentCenter()) {

					Flex inner = newFlexBuilder()
	    					.withName(flexGroup.getName())
	    					.withDirection(Axis.VERTICAL)
	    					.withMainAxisAlignment(flexGroup.getMainAxisAlignment())
	    					.withCrossAxisAlignment(flexGroup.getCrossAxisAlignment())
	    					.withStretch(Stretch.BOTH)
	    					.withCol(flexGroup.getCol())
	    					.withRow(flexGroup.getRow())
	    					.build();
					ListIterator<VisualElement> childIterator = flexGroup.getChildren().listIterator();
					while (childIterator.hasNext()) {
						VisualElement child = childIterator.next();
						
						if (child.getCol() < flexGroup.getCol() && !child.isHorizontalGrow()) {
							
							if (child.isVerticalGrow() && remain > 0.01) {
								double newRow = child.getRow() * (1 + remain / sumOfRowsOfGrow);
								child.setRow(newRow);
							}
							
							Flex wrapper = newFlexBuilder().withName(child.getName())
	        	   					.withDirection(Axis.HORIZONTAL)
	        	   					.withStretch(Stretch.BOTH)
	        	   					.withCol(flexGroup.getCol()).withRow(child.getRow()).build();
							childIterator.remove();
							Spacer spacer = newSpacerBuilder().withName("Spacer" + child.getName())
									.withRow(child.getRow()).withCol(flexGroup.getCol() - child.getCol()).build();
							
							if (flexGroup.getIsCrossAxisAlignmentStart()) {
								wrapper.getChildren().add(child);
								wrapper.getChildren().add(spacer);
							} else if (flexGroup.getIsCrossAxisAlignmentEnd()) {
								wrapper.getChildren().add(spacer);
								wrapper.getChildren().add(child);
							} else {
								spacer.setCol((flexGroup.getCol() - child.getCol()) / 2);
								wrapper.getChildren().add(spacer);
								wrapper.getChildren().add(child);
								Spacer otherSpacer = newSpacerBuilder().withName("SpacerEnd" + child.getName())
										.withRow(child.getRow()).withCol((flexGroup.getCol() - child.getCol())/2).build();
								wrapper.getChildren().add(otherSpacer);
							}
							inner.getChildren().add(wrapper);
						} else if (child.isHorizontalGrow()) {
							childIterator.remove();
							child.setCol(flexGroup.getCol());
							inner.getChildren().add(child);
						} else {
							childIterator.remove();
							inner.getChildren().add(child);
						}
						setLayout(child);
						
	        		}
					flexGroup.getChildren().add(inner);
				} else if (flexGroup.getIsCrossAxisAlignmentStretch()) {
					flexGroup.getChildren().stream().forEach(c -> {
						if (c.isVerticalGrow() && remain > 0.01) {
							double newRow = c.getRow() * (1 + remain / sumOfRowsOfGrow);
							c.setRow(newRow);
						}
						if (c.getCol() < flexGroup.getCol()) {
							c.setCol(flexGroup.getCol());
						}
						setLayout(c);
					});
				} else {
					flexGroup.getChildren().stream().forEach(c -> {
						if (c.isVerticalGrow() && remain > 0.01) {
							double newRow = c.getRow() * (1 + remain / sumOfRowsOfGrow);
							c.setRow(newRow);
						}
						setLayout(c);
					});
				}
			} else {
				flexGroup.getChildren().stream().forEach(c -> {
					if (c.isVerticalGrow() && remain > 0.01) {
						double newRow = c.getRow() * (1 + remain / sumOfRowsOfGrow);
						c.setRow(newRow);
					}
					setLayout(c);
				});
			}
			
		} else if (group instanceof TabController) {
			((TabController) group).getTabs().stream().forEach(t -> {
        		t.getElement().setCol(group.getCol());
        		t.getElement().setRow(group.getRow() - ((TabController) group).getControllerRow());
        		setLayout(t.getElement());
        	});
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
