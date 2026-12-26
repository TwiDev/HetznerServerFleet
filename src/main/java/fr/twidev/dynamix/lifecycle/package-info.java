/**
 * Creation, deletion and supervision of the nodes.
 *
 * <p>{@link fr.twidev.dynamix.lifecycle.NodeManager} coordinates everything else: it checks a request,
 * builds the script of the first boot, orders the server, connects it, and undoes the work if a step fails.
 */
package fr.twidev.dynamix.lifecycle;
