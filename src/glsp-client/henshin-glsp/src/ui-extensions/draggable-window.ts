import { injectable } from 'inversify';
import { AbstractWindow } from './window';

@injectable()
export abstract class AbstractDraggableWindow extends AbstractWindow {
    override async initializeContents(containerElement: HTMLElement): Promise<void> {
        super.initializeContents(containerElement);
        this.containerElement.classList.add('draggable');
        this.configureDraggable(this.containerElement, this.containerElement.parentElement!);
        this.initializeDraggableContents(this.contentWrapper);
    }

    protected abstract initializeDraggableContents(containerElement: HTMLElement): Promise<void>;

    protected override showCloseButton(): boolean {
        return true;
    }

    protected override showSubmitButton(): boolean {
        return true; // Default to false, subclasses can override
    }

    protected override onSubmit(): void {
        // Default implementation, subclasses should override if they show submit button
    }

    private configureDraggable(dragItem: HTMLElement, dropZone: HTMLElement): void {
        let isDragging = false;
        let currentX = 0;
        let currentY = 0;
        let initialX = 0;
        let initialY = 0;
        let xOffset = 0;
        let yOffset = 0;

        const dragStart = (e: MouseEvent) => {
            initialX = e.clientX - xOffset;
            initialY = e.clientY - yOffset;

            if (e.target === dragItem || (e.target as Element).closest('.base-window') || (e.target as Element).closest('.window-title')) {
                isDragging = true;
                dragItem.style.cursor = 'grabbing';
            }
        };

        const dragEnd = () => {
            initialX = currentX;
            initialY = currentY;
            isDragging = false;
            dragItem.style.cursor = 'grab';
        };

        const drag = (e: MouseEvent) => {
            if (isDragging) {
                e.preventDefault();
                currentX = e.clientX - initialX;
                currentY = e.clientY - initialY;
                xOffset = currentX;
                yOffset = currentY;

                dragItem.style.transform = `translate3d(${currentX}px, ${currentY}px, 0)`;
            }
        };

        dragItem.addEventListener('mousedown', dragStart);
        document.addEventListener('mouseup', dragEnd);
        document.addEventListener('mousemove', drag);
    }
}
