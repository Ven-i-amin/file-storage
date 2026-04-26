package org.lang.java.repository;

import org.lang.java.component.transaction.Transaction;
import org.lang.java.component.exception.ArchiveAlreadyExistsException;
import org.lang.java.component.exception.ArchiveNotFoundException;
import org.lang.java.component.exception.TransactionAlreadyStartedException;
import org.lang.java.component.exception.TransactionNotStartedException;
import org.lang.java.component.transaction.TransactionContext;
import org.lang.java.model.entity.Archive;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class ArchiveRepositoryInMemory implements ArchiveRepository {
    private long id = 0;

    private final List<Archive> archiveList = new ArrayList<>();
    private final ReentrantLock transactionLock = new ReentrantLock(true);
    private final ThreadLocal<TransactionContext<List<Archive>>> transactionContext = new ThreadLocal<>();

    private final Transaction transaction = new Transaction() {
        @Override
        public void start() {
            transactionLock.lock();

            try {
                if (transactionContext.get() != null) {
                    throw new TransactionAlreadyStartedException();
                }

                TransactionContext context = new TransactionContext(
                        id,
                        copyArchives(archiveList)
                );

                transactionContext.set(context);
            } catch (RuntimeException e) {
                transactionLock.unlock();
                throw e;
            }
        }

        @Override
        public void commit() {
            TransactionContext context = getTransactionContext();

            try {
                archiveList.clear();
                archiveList.addAll(copyArchives(context.workingArchives));
                id = context.workingId;
            } finally {
                transactionContext.remove();
                transactionLock.unlock();
            }
        }

        @Override
        public void rollback() {
            transactionContext.remove();
            transactionLock.unlock();
        }

        private TransactionContext<List<Archive>> getTransactionContext() {
            TransactionContext<List<Archive>> context = transactionContext.get();

            if (context == null) {
                throw new TransactionNotStartedException();
            }

            return context;
        }

        private List<Archive> copyArchives(List<Archive> archives) {
            return archives.stream()
                    .map(Archive::new)
                    .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        }
    };

    @Override
    public Optional<Archive> findById(Long archiveId) {
        transactionLock.lock();

        try {
            Archive foundedArchive = getWorkingArchives().stream()
                    .filter(archive -> archive.getId().equals(archiveId))
                    .findFirst()
                    .orElse(null);

            if (foundedArchive == null) {
                return Optional.empty();
            }

            return Optional.of(new Archive(foundedArchive));
        } finally {
            transactionLock.unlock();
        }
    }

    @Override
    public Optional<Archive> findByName(String archiveName) {
        transactionLock.lock();

        try {
            Archive foundedArchive = getWorkingArchives().stream()
                    .filter(archive -> archive.getArchiveName().equals(archiveName))
                    .findFirst()
                    .orElse(null);

            if (foundedArchive == null) {
                return Optional.empty();
            }

            return Optional.of(new Archive(foundedArchive));
        } finally {
            transactionLock.unlock();
        }
    }

    @Override
    public List<Archive> findAll() {
        transactionLock.lock();

        try {
            return getWorkingArchives().stream().map(Archive::new).toList();
        } finally {
            transactionLock.unlock();
        }
    }

    @Override
    public Archive save(Archive archive) {
        transactionLock.lock();

        try {
            if (archive.getId() == null) {
                return create(archive);
            }

            return findById(archive.getId())
                    .map(oldArchive -> update(oldArchive, archive))
                    .orElse(create(archive));
        } finally {
            transactionLock.unlock();
        }
    }

    private Archive create(Archive archive) {
        if (existByName(archive.getArchiveName())) {
            throw new ArchiveAlreadyExistsException(archive.getArchiveName());
        }

        Archive newArchive = new Archive(
                nextId(),
                archive.getArchiveName(),
                List.copyOf(archive.getFileNames()),
                Instant.now()
        );

        getWorkingArchives().add(newArchive);

        return new Archive(newArchive);
    }

    private Archive update(Archive oldArchive, Archive newArchive) {
        String newName = newArchive.getArchiveName();

        if (!oldArchive.getArchiveName().equals(newName) && existByName(newName)) {
            throw new ArchiveAlreadyExistsException(newArchive.getArchiveName());
        }

        getWorkingArchives().removeIf(archive -> archive.getId().equals(oldArchive.getId()));
        getWorkingArchives().add(new Archive(newArchive));

        return new Archive(newArchive);
    }


    @Override
    public Archive delete(String archiveName) {
        transactionLock.lock();

        try {
            Archive archive = getWorkingArchives().stream()
                    .filter(arch -> arch.getArchiveName().equals(archiveName))
                    .findFirst()
                    .orElseThrow(
                            () -> new ArchiveNotFoundException(archiveName)
                    );

            getWorkingArchives().removeIf(savedArchive -> savedArchive.getId().equals(archive.getId()));

            return new Archive(archive);
        } finally {
            transactionLock.unlock();
        }
    }

    @Override
    public boolean existByName(String archiveName) {
        transactionLock.lock();

        try {
            return getWorkingArchives().stream()
                    .anyMatch(archive -> archive.getArchiveName().equals(archiveName));
        } finally {
            transactionLock.unlock();
        }
    }

    private long nextId() {
        TransactionContext context = transactionContext.get();

        if (context != null) {
            return context.workingId++;
        }

        return id++;
    }

    @Override
    public Transaction getTransaction() {
        return transaction;
    }

    private List<Archive> getWorkingArchives() {
        TransactionContext<List<Archive>> context = transactionContext.get();

        if (context != null) {
            return context.savePath();
        }

        return archiveList;
    }
}
