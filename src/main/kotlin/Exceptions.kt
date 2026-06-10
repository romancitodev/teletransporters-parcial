package ar.edu.unsam.algo2

abstract class BusinessException(message: String): Exception(message);

class FullTripException: BusinessException("The trip is full, nobody can " +
        "onboard anymore");

class TooLateToOnboardException: BusinessException("The onboard is too late");

class InsufficientMoney: BusinessException("the passenger doesn't have enough money");

class TravelCardTooYoung: BusinessException("The travel card is too young to " +
        "apply")