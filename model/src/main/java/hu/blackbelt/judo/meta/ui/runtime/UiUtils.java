package hu.blackbelt.judo.meta.ui.runtime;

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Axis;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Stretch;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.CrossAxisAlignment;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Input;
import hu.blackbelt.judo.meta.ui.LayoutType;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.MainAxisAlignment;
import hu.blackbelt.judo.meta.ui.MaskRelation;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.Spacer;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.data.RelationType;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;

import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

public class UiUtils {

    public static final double EPSILON = 0.01;
    public static final String MASK = "Mask";
    public static final String MASK_RELATION = "MaskRelation";
    public static final String SPACER = "Spacer";
    public static final String WRAPPER = "Wrapper";
    public static final String INNER = "Inner";
    public static final String VERTICAL_LAYOUT = "VerticalLayout";
    public static final String GROUP = "Group";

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
    
    private static double getExtendedRow(VisualElement element, int rowHeight) {
        return (element instanceof Flex && ((Flex)element).isCard()) ?
                element.getRow() + ((Flex)element).getFrame().getMargin().getTop()/rowHeight + ((Flex)element).getFrame().getMargin().getBottom()/rowHeight : element.getRow();
    }

    public static String anchor(String str, String... anchor) {
        String ret = str;
        if (anchor.length > 0) {
            ret += "#" + anchor[0];
            if (anchor.length > 1) {
                ret += "/" + Arrays.stream(anchor).skip(1).collect(Collectors.joining("/"));
            }
        }
        return ret;
    }
    
    /**
     * Recursively regroups child elements of a container Visual Element, if they don't fit horizontally within the container element,
     * at the same time recalculates row value of the containers, if the children don't fit vertically.
     * Tab Elements of a TabController are first resized horizontally to match the TabController size. Tab elements are than reorganized recursively, then the row values are set to the biggest row value of all elements.
     *
     * @param element a VisualElement object
     * @param width the requested col size of the application
     * @param rowHeight pixels of one row
     */
    public static void organizeElements(VisualElement element, double width, int rowHeight) {
        if ((element instanceof Container)) {
            
            element.setCol(width);
            ListIterator<VisualElement> childIterator = ((Container) element).getChildren().listIterator();
            
            if (mustOrganizeHorizontally(element)) {
                Flex inner = newFlexBuilder()
                        .withName(anchor(element.getName(), INNER))
                        .withDirection(Axis.VERTICAL)
                        .withMainAxisAlignment(MainAxisAlignment.CENTER)
                        .withCrossAxisAlignment(CrossAxisAlignment.CENTER)
                        .withStretch(((Flex)element).getStretch())
                        .withCol(width)
                        .withRow(element.getRow())
                        .build();
                int groupCounter = 1;
                Flex group = newFlexBuilder()
                        .withName(anchor(element.getName(), GROUP, String.valueOf((groupCounter++))))
                        .withDirection(Axis.HORIZONTAL)
                        .withMainAxisAlignment(((Flex)element).getMainAxisAlignment())
                        .withCrossAxisAlignment(((Flex)element).getCrossAxisAlignment())
                        .withStretch(((Flex)element).getStretch())
                        .withCol(width)
                        .withRow(element.getRow())
                        .build();
                inner.getChildren().add(group);
                double columnCounter = 0;
                
                while (childIterator.hasNext()) {
                    VisualElement child = childIterator.next();
                    shrinkColSize(child, width);
                       
                       if (width < columnCounter + child.getCol()) {
                           
                           group = newFlexBuilder().withName(anchor(element.getName(), GROUP, String.valueOf((groupCounter++))))
                                .withDirection(Axis.HORIZONTAL)
                                .withMainAxisAlignment(((Flex)element).getMainAxisAlignment())
                                .withCrossAxisAlignment(((Flex)element).getCrossAxisAlignment())
                                .withStretch(((Flex)element).getStretch())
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
                       
                       organizeElements(child, child.getCol(), rowHeight);
                       
                       double row = getExtendedRow(child, rowHeight);
                       
                       if (group.getRow() < row) {
                           inner.setRow(inner.getRow() - group.getRow());
                           group.setRow(row);
                           inner.setRow(inner.getRow() + group.getRow());
                       }
                }
                ((Container) element).getChildren().add(inner);
                
                extendRowSize(element, inner.getRow());
                
            } else if (isVerticalFlex(element)) {
                
                double row = 0;
                
                while(childIterator.hasNext()) {
                    VisualElement child = childIterator.next();
                    shrinkColSize(child, width);
                    organizeElements(child, child.getCol(), rowHeight);
                    row = row + getExtendedRow(child, rowHeight);
                }
                
                extendRowSize(element, row);

            } else if (isHorizontalFlex(element)){
                
                double height = 0;
                
                while(childIterator.hasNext()) {
                    VisualElement child = childIterator.next();
                    shrinkColSize(child, width);
                    organizeElements(child, child.getCol(), rowHeight);
                    double row = getExtendedRow(child, rowHeight);
                    if (height < row) {
                        height = row;
                    }
                }
                extendRowSize(element, height);
            }
        } else if (element instanceof TabController) {
            
            ((TabController) element).getTabs().stream().forEach(t -> {
                t.getElement().setCol(width);
                organizeElements(t.getElement(), width, rowHeight);
                double row = getExtendedRow(t.getElement(), rowHeight);
                if (element.getRow() < row) {
                    element.setRow(row);
                }
            });
            
            ((TabController) element).getTabs().stream().forEach(t -> {
                t.getElement().setRow(element.getRow());
            });
            
            element.setRow(element.getRow() + ((TabController) element).getControllerRow());
        }
    }

    /**
     * Organizes the elements of the given application according to the given col value.
     * Iterates through the page definitions of the application, and organizes its page containers, if they have the given layout type.
     *
     * @param application    the application to be organized
     * @param layoutName    name of the layout type
     * @param layoutCol        col of the layout type
     * @param rowHeight pixels of one row
     */
    public static void organizeApplication(Application application, String layoutName, int layoutCol, int rowHeight) {
        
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
                    organizeElements(newContainer, layoutCol, rowHeight);
                    setLayout(newContainer, rowHeight);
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
     * @param containerToClone    the page container that needs to be cloned
     * @param layoutType        the layout type of the copy of the container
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
    
    public static void setLayout(VisualElement group, int rowHeight) {
        
        if (isHorizontalFlex(group)) {
            Flex flexGroup = (Flex) group;
            double remain = flexGroup.getCol() - getSumOfCols(flexGroup);
            double sumOfColsOfGrow = flexGroup.getChildren().stream()
                    .filter(c -> c.isHorizontalGrow())
                    .map(c -> c.getCol()).mapToDouble(Double::valueOf).sum();
            if (flexGroup.getChildren().stream().allMatch(c -> !c.isHorizontalGrow()) && remain > EPSILON) {
                if (flexGroup.getIsMainAxisAlignmentStart() || flexGroup.getIsMainAxisAlignmentEnd() || flexGroup.getIsMainAxisAlignmentCenter()) {
                    addSpacersForHorizontalMainStartEndCenter(flexGroup, remain);
                } else if (flexGroup.getIsMainAxisAlignmentSpaceBetween() || flexGroup.getIsMainAxisAlignmentSpaceAround()) {
                    addSpacersForHorizontalMainSpaceAroundSpaceBetween(flexGroup, remain);
                }
            }
            
            flexGroup.getChildren().stream().forEach(c -> {
                if (c.isHorizontalGrow() && remain > EPSILON && sumOfColsOfGrow > 0) {
                    double newCol = c.getCol() * (1 + remain / sumOfColsOfGrow);
                    c.setCol(newCol);
                }
                if (c.isVerticalGrow() || flexGroup.getIsCrossAxisAlignmentStretch()) {
                    if (c instanceof Flex && ((Flex) c).isCard()) {
                        c.setRow(flexGroup.getRow() - ((Flex) c).getFrame().getMargin().getTop()/rowHeight - ((Flex) c).getFrame().getMargin().getBottom()/rowHeight);
                    } else {
                        c.setRow(flexGroup.getRow());
                    }
                }
                setLayout(c, rowHeight);
            });
            
        } else if (isVerticalFlex(group)) {
            Flex flexGroup = (Flex) group;
            double sumOfRowsOfGrow = flexGroup.getChildren().stream()
                    .filter(c -> c.isVerticalGrow())
                    .map(c -> c.getRow()).mapToDouble(Double::valueOf).sum();
            
            double frameMargins = flexGroup.getChildren().stream()
                    .filter(c -> c instanceof Flex && ((Flex) c).isCard())
                    .map(f -> ((Flex) f).getFrame().getMargin().getTop()/rowHeight + ((Flex) f).getFrame().getMargin().getBottom()/rowHeight)
                    .mapToDouble(Double::valueOf).sum();
            
            double remain = flexGroup.getRow() - getSumOfRows(flexGroup) - frameMargins;

            if ((flexGroup.getIsCrossAxisAlignmentStart() ||
                    flexGroup.getIsCrossAxisAlignmentEnd() ||
                    flexGroup.getIsCrossAxisAlignmentCenter()) &&
                flexGroup.getChildren().stream().anyMatch(c -> c.getCol() < flexGroup.getCol())) {

                addSpacersForVeritcalCrossStartEndCenter(flexGroup, sumOfRowsOfGrow, remain, rowHeight);
            } else {
                flexGroup.getChildren().stream().forEach(c -> {
                    if (c.isVerticalGrow() && remain > EPSILON && sumOfRowsOfGrow > 0) {
                        double newRow = c.getRow() * (1 + remain / sumOfRowsOfGrow);
                        c.setRow(newRow);
                    }
                    if (c.isHorizontalGrow() || flexGroup.getIsCrossAxisAlignmentStretch()) {
                        c.setCol(flexGroup.getCol());
                    }
                    setLayout(c, rowHeight);
                });
            }
            
        } else if (group instanceof TabController) {
            ((TabController) group).getTabs().stream().forEach(t -> {
                t.getElement().setCol(group.getCol());
                t.getElement().setRow(group.getRow() - ((TabController) group).getControllerRow());
                setLayout(t.getElement(), rowHeight);
            });
        }
    }

    private static void addSpacersForVeritcalCrossStartEndCenter(Flex flexGroup, double sumOfRowsOfGrow, double remainingRows, int rowHeight) {
        if (flexGroup.getChildren().stream().anyMatch(child -> child.getCol() < flexGroup.getCol() && !child.isHorizontalGrow())) {
            
            Flex inner = newFlexBuilder().withName(anchor(flexGroup.getName(), INNER, VERTICAL_LAYOUT))
                    .withDirection(Axis.VERTICAL)
                    .withMainAxisAlignment(flexGroup.getMainAxisAlignment())
                    .withCrossAxisAlignment(flexGroup.getCrossAxisAlignment()).withStretch(Stretch.BOTH)
                    .withCol(flexGroup.getCol()).withRow(flexGroup.getRow()).build();
            ListIterator<VisualElement> childIterator = flexGroup.getChildren().listIterator();
            while (childIterator.hasNext()) {
                VisualElement child = childIterator.next();
                if (child.isVerticalGrow() && remainingRows > EPSILON) {
                    double newRow = child.getRow() * (1 + remainingRows / sumOfRowsOfGrow);
                    child.setRow(newRow);
                }
                if (child.getCol() < flexGroup.getCol() && !child.isHorizontalGrow()) {
                    double row = getExtendedRow(child, rowHeight);
                    Flex wrapper = newFlexBuilder().withName(anchor(child.getName(), WRAPPER)).withDirection(Axis.HORIZONTAL)
                            .withStretch(Stretch.BOTH).withCol(flexGroup.getCol()).withRow(row).build();
                    childIterator.remove();
                    Spacer spacer = newSpacerBuilder().withName(anchor(child.getName(), SPACER, "1")).withRow(row)
                            .withCol(flexGroup.getCol() - child.getCol()).build();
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
                        Spacer otherSpacer = newSpacerBuilder().withName(anchor(child.getName(), SPACER, "2")).withRow(row)
                                .withCol((flexGroup.getCol() - child.getCol()) / 2).build();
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
                setLayout(child, rowHeight);

            }
            flexGroup.getChildren().add(inner);
        } else {
            flexGroup.getChildren().stream().forEach(child -> {
                if (child.isVerticalGrow() && remainingRows > EPSILON) {
                    double newRow = child.getRow() * (1 + remainingRows / sumOfRowsOfGrow);
                    child.setRow(newRow);
                }
                
                if (child.isHorizontalGrow()) {
                    child.setCol(flexGroup.getCol());
                }
                
                setLayout(child, rowHeight);
                
            });
        }
    }

    private static void addSpacersForHorizontalMainSpaceAroundSpaceBetween(Flex flexGroup, double remainingCols) {
        int spacers = flexGroup.getChildren().size();
        
        double row = flexGroup.getRow();
        for (int i = 1; i < (spacers * 2 - 1); i+=2) {
            Spacer spacer = newSpacerBuilder().withName(anchor(flexGroup.getName(), SPACER, String.valueOf(i)))
                    .withRow(row).withStretch(Stretch.NONE).build();
            if (flexGroup.getIsMainAxisAlignmentSpaceBetween()) {
                spacer.setCol(remainingCols / (spacers - 1));
            } else {
                spacer.setCol(remainingCols / spacers);
            }
            flexGroup.getChildren().add(i, spacer);
        }
        
        if (flexGroup.getIsMainAxisAlignmentSpaceAround() || spacers == 1) {
            Spacer spacer1 = newSpacerBuilder().withName(anchor(flexGroup.getName(), SPACER, "First"))
                    .withRow(row).withCol(remainingCols / spacers / 2).withStretch(Stretch.NONE).build();
            Spacer spacer2 = newSpacerBuilder().withName(anchor(flexGroup.getName(), SPACER, "Last"))
                    .withRow(row).withCol(remainingCols / spacers / 2).withStretch(Stretch.NONE).build();
            flexGroup.getChildren().add(0, spacer1);
            flexGroup.getChildren().add(spacer2);
        }
    }

    private static void addSpacersForHorizontalMainStartEndCenter(Flex flexGroup, double remainingCols) {
        double row = flexGroup.getRow();
        Spacer spacer = newSpacerBuilder().withName(anchor(flexGroup.getName(), SPACER, "1"))
                .withRow(row).withCol(remainingCols).withStretch(Stretch.NONE).build();
        
        if (flexGroup.getIsMainAxisAlignmentStart()) {
            flexGroup.getChildren().add(spacer);
        } else if (flexGroup.getIsMainAxisAlignmentEnd()) {
            flexGroup.getChildren().add(0, spacer);
        } else {
            spacer.setCol(remainingCols / 2);
            flexGroup.getChildren().add(0, spacer);
            Spacer otherSpacer = newSpacerBuilder().withName(anchor(flexGroup.getName(), SPACER, "2"))
                    .withRow(row).withCol(remainingCols / 2).withStretch(Stretch.NONE).build();
            flexGroup.getChildren().add(otherSpacer);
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
    @SuppressWarnings("unchecked")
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
    
    public static String getFormattedMaskStringForPageDefinition(final PageDefinition page) {
    	if (page.getMask() == null) return "{}";
    	
    	String formattedMask = "{";
    	
    	formattedMask += getFormattedMaskAttributes(page.getMask().getAttributeTypes());
    	
    	if (page.getMask().getMaskRelations().isEmpty()) {
    		formattedMask += "}";
    		return formattedMask;
    	} else {
    		formattedMask += ",";
    	}
    	
    	for(int i=0; i < page.getMask().getMaskRelations().size(); i++) {
    		formattedMask += page.getMask().getMaskRelations().get(i).getRelationType().getName();
    		
    		formattedMask += "{";
    		formattedMask += getFormattedMaskAttributes(page.getMask().getMaskRelations().get(i).getAttributeTypes());
    		formattedMask += "}";
    		
    		if (i != page.getMask().getMaskRelations().size() - 1) {
    			formattedMask += ",";
    		}
    	}
    	
    	formattedMask += "}";
    	return formattedMask;
    }
    
    public static String getFormattedMaskStringForTable(final Table table) {
    	if (table.getPageDefinition().getMask() == null) return "{}";
    	
    	MaskRelation targetMaskRelation =
    			table.getPageDefinition().getMask().getMaskRelations().stream()
	    			.filter(maskRelation -> ((RelationType) table.getDataElement()).equals(maskRelation.getRelationType()))
	    			.findFirst()
	    			.orElse(null);
    	
    	if (targetMaskRelation == null) return "{}";
    	
    	String formattedMask = "{";
    	
    	formattedMask += getFormattedMaskAttributes(targetMaskRelation.getAttributeTypes());
    	
    	formattedMask += "}";
    	return formattedMask;
    }
    
    public static String getFormattedMaskStringForLink(final Link link) {
    	if (link.getPageDefinition().getMask() == null) return "{}";
    	
    	MaskRelation targetMaskRelation =
    			link.getPageDefinition().getMask().getMaskRelations().stream()
	    			.filter(maskRelation -> ((RelationType) link.getDataElement()).equals(maskRelation.getRelationType()))
	    			.findFirst()
	    			.orElse(null);
    	
    	if (targetMaskRelation == null) return "{}";
    	
    	String formattedMask = "{";
    	
    	formattedMask += getFormattedMaskAttributes(targetMaskRelation.getAttributeTypes());
    	
    	formattedMask += "}";
    	return formattedMask;
    }
    
    private static String getFormattedMaskAttributes(final List<AttributeType> attributes) {    	
    	return attributes.stream().map(attribute -> attribute.getName()).collect(Collectors.joining(","));
    }
    
    public static String getFormattedMaskStringForTableRange(final Table table) {
    	if (table.getPageDefinition().getMask() == null) return "{}";
    	
    	MaskRelation targetMaskRelation =
    			table.getPageDefinition().getMask().getMaskRelations().stream()
	    			.filter(maskRelation -> ((RelationType) table.getDataElement()).equals(maskRelation.getRelationType()))
	    			.findFirst()
	    			.orElse(null);
    	
    	if (targetMaskRelation == null) return "{}";
    	
    	String formattedMask = "{";
    	
		String attributes = getFormattedMaskAttributes(targetMaskRelation.getAttributeTypes());
    	formattedMask += attributes;
    	
    	if (!((RelationType) table.getDataElement()).isIsOptional()) {
        	formattedMask += getRequiredRelationsFormattedMask((RelationType) table.getDataElement(), attributes.isEmpty());
    	}
    	
    	formattedMask += "}";
    	return formattedMask;
    }
    
    public static String getFormattedMaskStringForLinkRange(final Link link) {
		if (link.getPageDefinition().getMask() == null) return "{}";
    	
    	MaskRelation targetMaskRelation =
    			link.getPageDefinition().getMask().getMaskRelations().stream()
	    			.filter(maskRelation -> ((RelationType) link.getDataElement()).equals(maskRelation.getRelationType()))
	    			.findFirst()
	    			.orElse(null);
    	
    	if (targetMaskRelation == null) return "{}";
    	
    	String formattedMask = "{";
    	
    	String attributes = getFormattedMaskAttributes(targetMaskRelation.getAttributeTypes());
    	formattedMask += attributes;
    	
    	if (!((RelationType) link.getDataElement()).isIsOptional()) {
        	formattedMask += getRequiredRelationsFormattedMask((RelationType) link.getDataElement(), attributes.isEmpty());
    	}
    	
    	formattedMask += "}";
    	return formattedMask;
    }
    
    private static String getFormattedMaskRequiredParts(final RelationType relation) {
    	String formattedMask = relation.getName() + "{";
    	
    	if (relation.getIsRelationKindComposition()) {
        	String attributes = getFormattedMaskAttributes(
        			relation.getTarget().getAttributes().stream().filter(attribute -> attribute.isIsRequired()).collect(Collectors.toList())
        		);
        	
        	formattedMask += attributes;
	    	formattedMask += getRequiredRelationsFormattedMask(relation, attributes.isEmpty());
    	}
    	
    	return formattedMask + "}";
    }
    
    private static String getRequiredRelationsFormattedMask(RelationType relation, boolean isAttributesStringEmpty) {
    	var requiredRelations = relation.getTarget().getRelations().stream().filter(rel -> !rel.isIsOptional()).collect(Collectors.toList());
    	
    	String formattedMask = "";
		for (int i = 0; i < requiredRelations.size(); i++) {
			if (i != 0 || !isAttributesStringEmpty) {
				formattedMask += ",";
			}
			formattedMask += getFormattedMaskRequiredParts(requiredRelations.get(i));
		}
		
		return formattedMask;
    }
    
    public static void setOrderForVisualElementOfPage(final PageDefinition page) {
    	page.getContainers().forEach(container -> setVisualElementOrder(container, new AtomicInteger(0)));
    }
    
    private static void setVisualElementOrder(final VisualElement visualElement, AtomicInteger order) {
    	if (visualElement instanceof Container) {
    		((Container) visualElement).getChildren().forEach(child -> setVisualElementOrder(child, order));
    	} else if (visualElement instanceof TabController) {
    		order.set(order.intValue() + 1);
    		visualElement.setOrder(order.intValue());
    		((TabController) visualElement).getTabs().forEach(tab -> setVisualElementOrder(tab.getElement(), order));
    	} else if (visualElement instanceof Button) {
    		order.set(order.intValue() + 1);
    		visualElement.setOrder(order.intValue());
    	} else if (visualElement instanceof Input) {
    		order.set(order.intValue() + 1);
    		visualElement.setOrder(order.intValue());
    	} else if (visualElement instanceof Link) {
    		order.set(order.intValue() + 1);
    		visualElement.setOrder(order.intValue());
    	} else if (visualElement instanceof Table) {
    		order.set(order.intValue() + 1);
    		visualElement.setOrder(order.intValue());
    	}
    }
}
