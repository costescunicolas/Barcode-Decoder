package main.scala

import Types.{Bit, Digit, Even, NoParity, Odd, One, Parity, Pixel, Str, Zero}

import scala.annotation.tailrec
import scala.collection.immutable

object Decoder {
  // TODO 1.1
  def toBit(s: Char): Bit = {
    s match {
      case '0' => Zero
      case '1' => One
      case _ => throw new IllegalArgumentException("Invalid character")
    }
  }
  def toBit(s: Int): Bit = {
    s match {
      case 0 => Zero
      case 1 => One
      case _ => throw new IllegalArgumentException("Invalid integer")
    }
  }

  // TODO 1.2
  def complement(c: Bit): Bit = {
    c match {
      case Zero => One
      case One => Zero
    }
  }

  // TODO 1.3
  val LStrings: List[String] = List("0001101", "0011001", "0010011", "0111101", "0100011",
    "0110001", "0101111", "0111011", "0110111", "0001011")
  val leftOddList: List[List[Bit]] = LStrings.map(_.toList.map(toBit)) // codificări L
  val rightList: List[List[Bit]] = leftOddList.map(_.map(complement)) // codificări R
  val leftEvenList: List[List[Bit]] = rightList.map(_.reverse)// codificări  G
  
  // TODO 1.4
  def group[A](l: List[A]): List[List[A]] = {
    l.foldRight(List[List[A]]()) { (element, acc) =>
      acc match {
        case group :: collection  => if (group.head == element) (element :: group) :: collection else List(element) :: acc
        case _ => List(element) :: acc
      }
    }
  }
  
  // TODO 1.5
  def runLength[A](l: List[A]): List[(Int, A)] = group(l).map(group => (group.length, group.head))
  
  case class RatioInt(n: Int, d: Int) extends Ordered[RatioInt] {
    require(d != 0, "Denominator cannot be zero")
    private val gcd = BigInt(n).gcd(BigInt(d)).toInt
    val a = n / gcd // numărător
    val b = d / gcd // numitor

    override def toString: String = s"$a/$b"

    override def equals(obj: Any): Boolean = obj match {
      case that: RatioInt => this.a.abs == that.a.abs &&
        this.b.abs == that.b.abs &&
        this.a.sign * this.b.sign == that.a.sign * that.b.sign
      case _ => false
    }

    // TODO 2.1
    def -(other: RatioInt): RatioInt = RatioInt(this.a * other.b - this.b * other.a, this.b * other.b)
    def +(other: RatioInt): RatioInt = RatioInt(this.a * other.b + this.b * other.a, this.b * other.b)
    def *(other: RatioInt): RatioInt = RatioInt(this.a * other.a, this.b * other.b)
    def /(other: RatioInt): RatioInt = RatioInt(this.a * other.b, this.b * other.a)

    // TODO 2.2
    def compare(other: RatioInt): Int = {
      if (this.a * other.b < this.b * other.a) -1
      else if (this.a * other.b == this.b * other.a) 0
      else 1
    }
  }
  
  // TODO 3.1
  private def lengthList[A](l: List[(Int, A)]): Int = l.foldRight(0)((group, acc) => group._1 + acc)
  def scaleToOne[A](l: List[(Int, A)]): List[(RatioInt, A)] = l.map(group => (RatioInt(group._1, lengthList(l)), group._2))

  // TODO 3.2
  def scaledRunLength(l: List[(Int, Bit)]): (Bit, List[RatioInt]) = (l.head._2, scaleToOne(l).map(_._1))
  // TODO 3.3
  def toParities(s: Str): List[Parity] = {

    s.toList.map(c => {
      if (c == 'G') Even
      else if (c == 'L') Odd
      else NoParity
    })
  }
  // TODO 3.4
  val PStrings: List[String] = List("LLLLLL", "LLGLGG", "LLGGLG", "LLGGGL", "LGLLGG",
    "LGGLLG", "LGGGLL", "LGLGLG", "LGLGGL", "LGGLGL")
  val leftParityList: List[List[Parity]] = PStrings.map(group => toParities(group.toList))

  // TODO 3.5
  type SRL = (Bit, List[RatioInt])
  val leftOddSRL:  List[SRL] = leftOddList.map(runLength).map(scaledRunLength)
  val leftEvenSRL:  List[SRL] = leftEvenList.map(runLength).map(scaledRunLength)
  val rightSRL:  List[SRL] = rightList.map(runLength).map(scaledRunLength)

  // TODO 4.1

  def distance(l1: SRL, l2: SRL): RatioInt = {
    if (l1._1 == l2._1) {
      l1._2.zip(l2._2).foldRight(RatioInt(0, 1))((group, acc) => {
        if (group._1.compare(group._2) < 0) acc + (group._2 - group._1)
        else acc + (group._1 - group._2)
      })
    }
    else RatioInt(100, 1)
  }
  private def minDistance(list: List[(RatioInt, Int)]): (RatioInt, Digit) = {
    list match {
      case Nil => (RatioInt(100, 1), -1)
      case x :: Nil => x
      case x :: xs => if (x._1.compare(minDistance(xs)._1) <= 0) x else minDistance(xs)
    }
  }

  // TODO 4.2
  def bestMatch(SRL_Codes: List[SRL], digitCode: SRL): (RatioInt, Digit) = minDistance(SRL_Codes.map(distance(_, digitCode)).zipWithIndex)

  // TODO 4.3
  def bestLeft(digitCode: SRL): (Parity, Digit) = {
    val odd = bestMatch(leftOddSRL, digitCode)
    val even = bestMatch(leftEvenSRL, digitCode)
    if (odd._1.compare(even._1) < 0) (Odd, odd._2)
    else (Even, even._2)
  }
  
  // TODO 4.4
  def bestRight(digitCode: SRL): (Parity, Digit) = (NoParity, bestMatch(rightSRL, digitCode)._2)

  def chunkWith[A](f: List[A] => (List[A], List[A]))(l: List[A]): List[List[A]] = {
    l match {
      case Nil => Nil
      case _ =>
        val (h, t) = f(l)
        h :: chunkWith(f)(t)
    }
  }
  
  def chunksOf[A](n: Int)(l: List[A]): List[List[A]] =
    chunkWith((l: List[A]) => l.splitAt(n))(l)

  // TODO 4.5
  def findLast12Digits(rle:  List[(Int, Bit)]): List[(Parity, Digit)] = {
    chunksOf(4)(rle.slice(3, 27)).map(scaledRunLength).map(bestLeft)
      ::: chunksOf(4)(rle.slice(32, 56)).map(scaledRunLength).map(bestRight)
  }

  // TODO 4.6

  @tailrec
  private def compareLists(l1: List[Parity], l2: List[Parity]): Boolean = {
    (l1, l2) match {
      case (Nil, Nil) => true
      case (x :: xs, y :: ys) => if (x == y) compareLists(xs, ys) else false
      case (_, _) => false
    }
  }

  def firstDigit(l: List[(Parity, Digit)]): Option[Digit] = {
    val firstGroup = l.take(6).map(_._1)
    val digits = leftParityList.zipWithIndex

    val existingList = digits.filter(group => compareLists(group._1, firstGroup))
    existingList match {
      case Nil => None
      case _ => if (existingList.head._2 == -1) None else Some(existingList.head._2)
    }
  }
  // TODO 4.7
  def checkDigit(l: List[Digit]): Digit = {
    val sum = l.zipWithIndex.foldRight(0)((digit, acc) => {
      if (digit._2 % 2 == 0) acc + digit._1
      else acc + 3 * digit._1
    })
    (10 - (sum % 10)) % 10
  }
  
  // TODO 4.8

  private def show(x: Option[Digit]): Digit = {
    x match {
      case Some(d) => d
      case None => -1
    }
  }
  def verifyCode(code: List[(Parity, Digit)]): Option[String] = {
    if (code.length != 13) None
    else {
      val first = firstDigit(code.tail)
      val last = checkDigit(code.take(code.length - 1).map(_._2))
      if (show(first) == code.head._2 && last == code.drop(code.length - 1).head._2) {
        Some(code.map(_._2.toString).foldRight("")(_ + _))
      }
      else None
    }
  }
  
  // TODO 4.9
  def solve(rle:  List[(Int, Bit)]): Option[String] = {
    println(rle)
    verifyCode((NoParity, show(firstDigit(findLast12Digits(rle)))) :: findLast12Digits(rle))
  }

  def checkRow(row: List[Pixel]): List[List[(Int, Bit)]] = {
    val rle = runLength(row);

    def condition(sl: List[(Int, Pixel)]): Boolean = {
      if (sl.isEmpty) false
      else if (sl.size < 59) false
      else sl.head._2 == 1 &&
        sl.head._1 == sl.drop(2).head._1 &&
        sl.drop(56).head._1 == sl.drop(58).head._1
    }

    rle.sliding(59, 1)
      .filter(condition)
      .toList
      .map(_.map(pair => (pair._1, toBit(pair._2))))
  }
}


