# Frequently asked questions

## Do I need MineColonies Compatibility or Tweaks?

No. Polished MineColonies works independently of those addons. That does not certify every combination with them.

## Is this a visual-only addon?

No. Many improvements are interface-only, but reserves, Crusher processing, optimization, teleportation and other server-backed features affect gameplay. They have independent settings. See [Features](Features) and [Configuration](Configuration).

## Why does enabling a checkbox not enable the server feature?

The server controls its own behavior for all players. A client checkbox cannot override a disabled server setting or provide a missing service. Also reopen the affected menu after changing settings.

## Why does JEI autofill still need Done?

Dragging fills a preview; Done confirms teaching. Closing without Done teaches nothing. In the alchemist window, the three bottles show the base potion and the ingredient shows the next step. Missing prerequisites are taught in order. If capacity is insufficient or recipes change concurrently, check the learned list before trying again.

## Why are some research projects waiting?

Research slots and researchers are different limits. Opening another project does not create another researcher. The displayed Active count is the smaller of assigned researchers and started projects; Waiting is the remaining started projects, not empty slots. For example, four researchers and two projects show Active: 2, Waiting: 0. This is a staffing summary, not a measurement of every worker's activity each tick.

## What is the difference between warehouse reserves and Minimum Stock?

Composter/Crusher reserves limit what automatic processing may draw from stored materials. The native Minimum Stock page requests stock in stacks; the addon makes those entries editable and shows their total item counts. Dragging that page changes personal display order, not supply priority.

## Why does the Warehouse ask for two SSN items?

Insert a **Storage Inventory** and **Storage Network Root** into the dedicated equipment slots on its Inventory tab. The equipment is protected from ordinary rack sorting. Once active, the tab shows SSN instead of these slots. This integration uses Storage Inventory, not Storage Request Table.

## Does history include events before installation?

Not a complete timeline. Earlier events that were never recorded cannot be reliably reconstructed. Existing partial histories show a recording-start notice; newly created citizens recorded from arrival do not need that notice. Old ambiguous entries are preserved rather than automatically guessed or deleted.

## Does Hot Boots affect guards in every colony?

The guard must patrol a mine and its own colony must have completed Hot Boots research. The shared server switch permits the feature; it does not grant the research to other colonies.

## Can Colony Map 2 bypass teleport restrictions?

No. Teleportation remains subject to the implemented world/server rules and colony permissions. Enabling the client interface does not override a disabled server feature.

## Can I undo optimization or remove the addon to reset changes?

Optimization runs only when a button is pressed and has no automatic undo. Disabling a feature does not reverse completed actions. Restore a complete backup if rollback is necessary. Removing the addon can leave its registered items unresolved.

## Where is the 1.21.1 version?

It is not available yet. Porting, dependency selection and validation are separate work; renaming the 1.20.1 JAR will not make it compatible.
